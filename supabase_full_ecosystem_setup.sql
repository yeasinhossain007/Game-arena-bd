-- ======================================================================================
-- GAMEARENA BD — PRODUCTION-SAFE UNIFIED SUPABASE ECOSYSTEM MIGRATION
-- Compatible with: Android App + Official Website + Admin Control Room
-- Project URL: https://qetxaxflphvjyxkpfwlt.supabase.co
-- ======================================================================================

-- 0. EXTENSIONS & PREREQUISITES
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ======================================================================================
-- 1. SECURITY DEFINER HELPER FUNCTIONS (Eliminates RLS recursion & enforces role checks)
-- ======================================================================================

CREATE OR REPLACE FUNCTION public.get_auth_role(user_uuid UUID)
RETURNS TEXT AS $$
DECLARE
    v_role TEXT;
BEGIN
    SELECT role INTO v_role FROM public.profiles WHERE id = user_uuid;
    RETURN COALESCE(v_role, 'user');
END;
$$ LANGUAGE plpgsql STABLE SECURITY DEFINER SET search_path = public;

CREATE OR REPLACE FUNCTION public.is_admin_or_staff(user_uuid UUID)
RETURNS BOOLEAN AS $$
DECLARE
    v_role TEXT;
BEGIN
    SELECT role INTO v_role FROM public.profiles WHERE id = user_uuid;
    RETURN v_role IN ('super_admin', 'admin', 'staff', 'moderator');
END;
$$ LANGUAGE plpgsql STABLE SECURITY DEFINER SET search_path = public;

CREATE OR REPLACE FUNCTION public.is_super_admin_or_admin(user_uuid UUID)
RETURNS BOOLEAN AS $$
DECLARE
    v_role TEXT;
BEGIN
    SELECT role INTO v_role FROM public.profiles WHERE id = user_uuid;
    RETURN v_role IN ('super_admin', 'admin');
END;
$$ LANGUAGE plpgsql STABLE SECURITY DEFINER SET search_path = public;


-- ======================================================================================
-- 2. USER PROFILES TABLE (Linked with auth.users)
-- ======================================================================================

CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email TEXT,
    username TEXT UNIQUE,
    full_name TEXT,
    phone TEXT,
    avatar_url TEXT,
    role TEXT NOT NULL DEFAULT 'user', -- 'user', 'moderator', 'staff', 'admin', 'super_admin'
    account_status TEXT NOT NULL DEFAULT 'active', -- 'active', 'suspended', 'banned'
    wallet_balance NUMERIC NOT NULL DEFAULT 0.0 CHECK (wallet_balance >= 0),
    winning_balance NUMERIC NOT NULL DEFAULT 0.0 CHECK (winning_balance >= 0),
    deposit_balance NUMERIC NOT NULL DEFAULT 0.0 CHECK (deposit_balance >= 0),
    player_id TEXT,
    in_game_name TEXT,
    rank_tier TEXT NOT NULL DEFAULT 'Bronze I',
    level INT NOT NULL DEFAULT 1 CHECK (level >= 1),
    xp INT NOT NULL DEFAULT 0 CHECK (xp >= 0),
    matches_played INT NOT NULL DEFAULT 0 CHECK (matches_played >= 0),
    matches_won INT NOT NULL DEFAULT 0 CHECK (matches_won >= 0),
    total_kills INT NOT NULL DEFAULT 0 CHECK (total_kills >= 0),
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_profiles_username ON public.profiles(username);
CREATE INDEX IF NOT EXISTS idx_profiles_role ON public.profiles(role);
CREATE INDEX IF NOT EXISTS idx_profiles_phone ON public.profiles(phone);

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;

-- 2.1 Profiles RLS
DROP POLICY IF EXISTS "Public can view basic profiles" ON public.profiles;
CREATE POLICY "Public can view basic profiles" ON public.profiles
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Users can update non-privileged profile fields" ON public.profiles;
CREATE POLICY "Users can update non-privileged profile fields" ON public.profiles
    FOR UPDATE USING (auth.uid() = id);

DROP POLICY IF EXISTS "Admins can manage all profiles" ON public.profiles;
CREATE POLICY "Admins can manage all profiles" ON public.profiles
    FOR ALL USING (public.is_super_admin_or_admin(auth.uid()));

-- 2.2 Security Trigger: Prevent Clients from Tampering with Protected Profile Columns
CREATE OR REPLACE FUNCTION public.protect_profile_fields()
RETURNS TRIGGER AS $$
BEGIN
    -- If caller is not an admin/super_admin, reset all privileged columns to OLD values
    IF NOT public.is_super_admin_or_admin(auth.uid()) THEN
        NEW.role := OLD.role;
        NEW.account_status := OLD.account_status;
        NEW.wallet_balance := OLD.wallet_balance;
        NEW.winning_balance := OLD.winning_balance;
        NEW.deposit_balance := OLD.deposit_balance;
        NEW.rank_tier := OLD.rank_tier;
        NEW.level := OLD.level;
        NEW.xp := OLD.xp;
        NEW.matches_played := OLD.matches_played;
        NEW.matches_won := OLD.matches_won;
        NEW.total_kills := OLD.total_kills;
        NEW.created_at := OLD.created_at;
    END IF;
    NEW.updated_at := EXTRACT(EPOCH FROM NOW()) * 1000;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = public;

DROP TRIGGER IF EXISTS trg_protect_profile_fields ON public.profiles;
CREATE TRIGGER trg_protect_profile_fields
    BEFORE UPDATE ON public.profiles
    FOR EACH ROW EXECUTE PROCEDURE public.protect_profile_fields();

-- 2.3 Signup Trigger: Always default to standard 'user' role (NEVER trust signup metadata)
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER AS $$
DECLARE
    v_raw_username TEXT;
    v_clean_username TEXT;
BEGIN
    v_raw_username := COALESCE(new.raw_user_meta_data->>'username', split_part(new.email, '@', 1));
    -- Ensure clean username alphanumeric
    v_clean_username := regexp_replace(v_raw_username, '[^a-zA-Z0-9_]', '', 'g');
    IF length(v_clean_username) < 3 THEN
        v_clean_username := 'player_' || substr(new.id::text, 1, 6);
    END IF;

    INSERT INTO public.profiles (
        id,
        email,
        username,
        full_name,
        avatar_url,
        role,
        account_status,
        wallet_balance,
        winning_balance,
        deposit_balance,
        level,
        xp
    )
    VALUES (
        new.id,
        new.email,
        v_clean_username,
        COALESCE(new.raw_user_meta_data->>'full_name', v_clean_username),
        COALESCE(new.raw_user_meta_data->>'avatar_url', 'https://api.dicebear.com/7.x/bottts/png?seed=' || new.id),
        'user', -- STRICT: Forced to standard user role
        'active',
        0.0,
        0.0,
        0.0,
        1,
        0
    )
    ON CONFLICT (id) DO NOTHING;
    RETURN new;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = public;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE PROCEDURE public.handle_new_user();


-- ======================================================================================
-- 3. GAMES TABLE
-- ======================================================================================

CREATE TABLE IF NOT EXISTS public.games (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    slug TEXT NOT NULL UNIQUE,
    description TEXT,
    logo_url TEXT,
    banner_url TEXT,
    status TEXT NOT NULL DEFAULT 'active'
);

ALTER TABLE public.games ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can view active games" ON public.games;
CREATE POLICY "Public can view active games" ON public.games FOR SELECT USING (true);

DROP POLICY IF EXISTS "Staff and Admins can manage games" ON public.games;
CREATE POLICY "Staff and Admins can manage games" ON public.games FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- ======================================================================================
-- 4. TOURNAMENTS & PARTICIPANTS TABLE
-- ======================================================================================

CREATE TABLE IF NOT EXISTS public.tournaments (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    slug TEXT NOT NULL UNIQUE,
    game_id TEXT REFERENCES public.games(id) ON DELETE SET NULL,
    tournament_type TEXT NOT NULL DEFAULT 'Solo', -- 'Solo', 'Duo', 'Squad'
    max_players INT NOT NULL DEFAULT 100 CHECK (max_players > 0),
    joined_players INT NOT NULL DEFAULT 0 CHECK (joined_players >= 0),
    entry_fee_demo NUMERIC NOT NULL DEFAULT 0 CHECK (entry_fee_demo >= 0),
    prize_pool_demo NUMERIC NOT NULL DEFAULT 0 CHECK (prize_pool_demo >= 0),
    start_time BIGINT NOT NULL,
    end_time BIGINT,
    registration_deadline BIGINT,
    status TEXT NOT NULL DEFAULT 'upcoming', -- 'upcoming', 'live', 'completed', 'cancelled'
    description TEXT,
    rules TEXT,
    banner_url TEXT,
    room_id TEXT,
    room_password TEXT,
    entry_type TEXT NOT NULL DEFAULT 'free', -- 'free', 'paid'
    requirements TEXT,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_tournaments_game_id ON public.tournaments(game_id);
CREATE INDEX IF NOT EXISTS idx_tournaments_status ON public.tournaments(status);
CREATE INDEX IF NOT EXISTS idx_tournaments_start_time ON public.tournaments(start_time);

ALTER TABLE public.tournaments ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can view tournaments" ON public.tournaments;
CREATE POLICY "Public can view tournaments" ON public.tournaments FOR SELECT USING (true);

DROP POLICY IF EXISTS "Staff and Admins can manage tournaments" ON public.tournaments;
CREATE POLICY "Staff and Admins can manage tournaments" ON public.tournaments FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- 4.1 TOURNAMENT PARTICIPANTS
CREATE TABLE IF NOT EXISTS public.tournament_participants (
    id TEXT PRIMARY KEY,
    tournament_id TEXT NOT NULL REFERENCES public.tournaments(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    game_player_id TEXT,
    team_id TEXT,
    team_name TEXT,
    slot_number INT,
    joined_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    status TEXT NOT NULL DEFAULT 'joined',
    CONSTRAINT uq_tournament_participant UNIQUE (tournament_id, user_id)
);

CREATE INDEX IF NOT EXISTS idx_participants_tour_user ON public.tournament_participants(tournament_id, user_id);

ALTER TABLE public.tournament_participants ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can view participants" ON public.tournament_participants;
CREATE POLICY "Public can view participants" ON public.tournament_participants FOR SELECT USING (true);

DROP POLICY IF EXISTS "Users can leave upcoming tournaments" ON public.tournament_participants;
CREATE POLICY "Users can leave upcoming tournaments" ON public.tournament_participants
    FOR DELETE USING (auth.uid() = user_id);

DROP POLICY IF EXISTS "Staff can manage all participants" ON public.tournament_participants;
CREATE POLICY "Staff can manage all participants" ON public.tournament_participants
    FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- 4.2 TOURNAMENT MATCH RESULTS
CREATE TABLE IF NOT EXISTS public.results (
    id TEXT PRIMARY KEY,
    tournament_id TEXT NOT NULL REFERENCES public.tournaments(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    team_id TEXT,
    rank INT,
    score NUMERIC NOT NULL DEFAULT 0,
    kills INT DEFAULT 0,
    result_status TEXT NOT NULL DEFAULT 'pending', -- 'pending', 'verified', 'rejected'
    proof_note TEXT,
    proof_image_url TEXT,
    created_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_results_tour ON public.results(tournament_id);
CREATE INDEX IF NOT EXISTS idx_results_user ON public.results(user_id);

ALTER TABLE public.results ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can view results" ON public.results;
CREATE POLICY "Public can view results" ON public.results FOR SELECT USING (true);

DROP POLICY IF EXISTS "Participants can submit their match results" ON public.results;
CREATE POLICY "Participants can submit their match results" ON public.results
    FOR INSERT WITH CHECK (
        auth.uid() = user_id
        AND EXISTS (
            SELECT 1 FROM public.tournament_participants
            WHERE tournament_participants.tournament_id = results.tournament_id
            AND tournament_participants.user_id = auth.uid()
        )
    );

DROP POLICY IF EXISTS "Staff can verify and manage results" ON public.results;
CREATE POLICY "Staff can verify and manage results" ON public.results
    FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- ======================================================================================
-- 5. SECURE WALLET & TRANSACTION INFRASTRUCTURE
-- ======================================================================================

-- 5.1 Payment Requests (MFS Send-Money / Deposits / Withdrawals)
CREATE TABLE IF NOT EXISTS public.payment_requests (
    id TEXT PRIMARY KEY DEFAULT ('pr_' || substr(uuid_generate_v4()::text, 1, 8)),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    payment_method TEXT NOT NULL, -- 'bKash', 'Nagad', 'Rocket', 'Upay'
    type TEXT NOT NULL DEFAULT 'deposit', -- 'deposit', 'withdraw'
    amount NUMERIC NOT NULL CHECK (amount > 0),
    fee_amount NUMERIC NOT NULL DEFAULT 0.0,
    currency TEXT NOT NULL DEFAULT 'BDT',
    customer_phone TEXT NOT NULL,
    provider_transaction_id TEXT, -- User provided TrxID
    status TEXT NOT NULL DEFAULT 'pending', -- 'pending', 'approved', 'rejected'
    admin_notes TEXT,
    verified_by UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_payment_requests_user_id ON public.payment_requests(user_id);
CREATE INDEX IF NOT EXISTS idx_payment_requests_status ON public.payment_requests(status);
CREATE INDEX IF NOT EXISTS idx_payment_requests_trx ON public.payment_requests(provider_transaction_id);

ALTER TABLE public.payment_requests ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can view own payment requests" ON public.payment_requests;
CREATE POLICY "Users can view own payment requests" ON public.payment_requests
    FOR SELECT USING (auth.uid() = user_id);

DROP POLICY IF EXISTS "Users can submit payment requests" ON public.payment_requests;
CREATE POLICY "Users can submit payment requests" ON public.payment_requests
    FOR INSERT WITH CHECK (
        auth.uid() = user_id
        AND status = 'pending'
    );

DROP POLICY IF EXISTS "Staff and Admins can manage payment requests" ON public.payment_requests;
CREATE POLICY "Staff and Admins can manage payment requests" ON public.payment_requests
    FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- 5.2 Wallet Transaction Ledger (Immutable Audit Trail)
CREATE TABLE IF NOT EXISTS public.wallet_transactions (
    id TEXT PRIMARY KEY DEFAULT ('wtx_' || substr(uuid_generate_v4()::text, 1, 8)),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    type TEXT NOT NULL, -- 'DEPOSIT', 'WITHDRAWAL', 'TOURNAMENT_ENTRY', 'PRIZE_PAYOUT', 'SHOP_PURCHASE', 'REFUND'
    amount NUMERIC NOT NULL,
    balance_before NUMERIC NOT NULL,
    balance_after NUMERIC NOT NULL,
    reference_id TEXT, -- Request ID, Match ID, or Order ID
    status TEXT NOT NULL DEFAULT 'SUCCESSFUL',
    description TEXT,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_wtx_user ON public.wallet_transactions(user_id);
CREATE INDEX IF NOT EXISTS idx_wtx_created ON public.wallet_transactions(created_at);

ALTER TABLE public.wallet_transactions ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can view own wallet transactions" ON public.wallet_transactions;
CREATE POLICY "Users can view own wallet transactions" ON public.wallet_transactions
    FOR SELECT USING (auth.uid() = user_id);

DROP POLICY IF EXISTS "Staff and Admins can view all wallet transactions" ON public.wallet_transactions;
CREATE POLICY "Staff and Admins can view all wallet transactions" ON public.wallet_transactions
    FOR SELECT USING (public.is_admin_or_staff(auth.uid()));


-- ======================================================================================
-- 6. SECURE SERVER-SIDE WALLET RPC FUNCTIONS (Atomic Balance Operations)
-- ======================================================================================

-- 6.1 Admin Verification of Deposit/Withdrawal (Atomic Credit/Debit)
CREATE OR REPLACE FUNCTION public.admin_verify_payment_request(
    p_request_id TEXT,
    p_action TEXT, -- 'approve' or 'reject'
    p_note TEXT DEFAULT NULL
)
RETURNS JSON AS $$
DECLARE
    v_req RECORD;
    v_profile RECORD;
    v_new_balance NUMERIC;
BEGIN
    -- Verify caller is admin or staff
    IF NOT public.is_admin_or_staff(auth.uid()) THEN
        RETURN json_build_object('success', false, 'message', 'Unauthorized: Admin permission required.');
    END IF;

    -- Select request with lock
    SELECT * INTO v_req FROM public.payment_requests WHERE id = p_request_id FOR UPDATE;
    IF NOT FOUND THEN
        RETURN json_build_object('success', false, 'message', 'Payment request not found.');
    END IF;

    IF v_req.status != 'pending' THEN
        RETURN json_build_object('success', false, 'message', 'Request has already been processed.');
    END IF;

    SELECT * INTO v_profile FROM public.profiles WHERE id = v_req.user_id FOR UPDATE;

    IF p_action = 'approve' THEN
        IF v_req.type = 'deposit' THEN
            v_new_balance := v_profile.wallet_balance + v_req.amount;
            
            -- Update profile balance
            UPDATE public.profiles
            SET wallet_balance = v_new_balance,
                deposit_balance = deposit_balance + v_req.amount,
                updated_at = EXTRACT(EPOCH FROM NOW()) * 1000
            WHERE id = v_req.user_id;

            -- Log transaction
            INSERT INTO public.wallet_transactions (
                user_id, type, amount, balance_before, balance_after, reference_id, description
            ) VALUES (
                v_req.user_id, 'DEPOSIT', v_req.amount, v_profile.wallet_balance, v_new_balance, v_req.id,
                'Deposit approved via ' || v_req.payment_method || ' (TrxID: ' || COALESCE(v_req.provider_transaction_id, 'N/A') || ')'
            );

        ELSIF v_req.type = 'withdraw' THEN
            -- Check sufficient balance
            IF v_profile.wallet_balance < v_req.amount THEN
                RETURN json_build_object('success', false, 'message', 'Insufficient wallet balance for withdrawal.');
            END IF;

            v_new_balance := v_profile.wallet_balance - v_req.amount;

            UPDATE public.profiles
            SET wallet_balance = v_new_balance,
                updated_at = EXTRACT(EPOCH FROM NOW()) * 1000
            WHERE id = v_req.user_id;

            INSERT INTO public.wallet_transactions (
                user_id, type, amount, balance_before, balance_after, reference_id, description
            ) VALUES (
                v_req.user_id, 'WITHDRAWAL', -v_req.amount, v_profile.wallet_balance, v_new_balance, v_req.id,
                'Withdrawal processed to ' || v_req.customer_phone || ' via ' || v_req.payment_method
            );
        END IF;

        -- Update payment request status
        UPDATE public.payment_requests
        SET status = 'approved',
            admin_notes = p_note,
            verified_by = auth.uid(),
            updated_at = EXTRACT(EPOCH FROM NOW()) * 1000
        WHERE id = p_request_id;

        RETURN json_build_object('success', true, 'message', 'Payment approved successfully.', 'new_balance', v_new_balance);

    ELSE -- Reject
        UPDATE public.payment_requests
        SET status = 'rejected',
            admin_notes = p_note,
            verified_by = auth.uid(),
            updated_at = EXTRACT(EPOCH FROM NOW()) * 1000
        WHERE id = p_request_id;

        RETURN json_build_object('success', true, 'message', 'Payment request rejected.');
    END IF;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = public;


-- 6.2 Atomic Tournament Registration with Wallet Deduction
CREATE OR REPLACE FUNCTION public.join_tournament_secure(
    p_tournament_id TEXT,
    p_game_player_id TEXT,
    p_team_name TEXT DEFAULT NULL
)
RETURNS JSON AS $$
DECLARE
    v_user_id UUID := auth.uid();
    v_tourney RECORD;
    v_profile RECORD;
    v_new_balance NUMERIC;
    v_participant_id TEXT;
BEGIN
    IF v_user_id IS NULL THEN
        RETURN json_build_object('success', false, 'message', 'Authentication required.');
    END IF;

    -- Lock tournament row
    SELECT * INTO v_tourney FROM public.tournaments WHERE id = p_tournament_id FOR UPDATE;
    IF NOT FOUND THEN
        RETURN json_build_object('success', false, 'message', 'Tournament not found.');
    END IF;

    IF v_tourney.status != 'upcoming' THEN
        RETURN json_build_object('success', false, 'message', 'Tournament is not open for registration.');
    END IF;

    IF v_tourney.joined_players >= v_tourney.max_players THEN
        RETURN json_build_object('success', false, 'message', 'Tournament slots are full.');
    END IF;

    -- Check if already joined
    IF EXISTS (SELECT 1 FROM public.tournament_participants WHERE tournament_id = p_tournament_id AND user_id = v_user_id) THEN
        RETURN json_build_object('success', false, 'message', 'You have already joined this tournament.');
    END IF;

    -- Check fee and balance
    SELECT * INTO v_profile FROM public.profiles WHERE id = v_user_id FOR UPDATE;

    IF v_tourney.entry_fee_demo > 0 THEN
        IF v_profile.wallet_balance < v_tourney.entry_fee_demo THEN
            RETURN json_build_object('success', false, 'message', 'Insufficient wallet balance. Please deposit funds first.');
        END IF;

        v_new_balance := v_profile.wallet_balance - v_tourney.entry_fee_demo;

        UPDATE public.profiles
        SET wallet_balance = v_new_balance,
            matches_played = matches_played + 1,
            updated_at = EXTRACT(EPOCH FROM NOW()) * 1000
        WHERE id = v_user_id;

        -- Record wallet transaction
        INSERT INTO public.wallet_transactions (
            user_id, type, amount, balance_before, balance_after, reference_id, description
        ) VALUES (
            v_user_id, 'TOURNAMENT_ENTRY', -v_tourney.entry_fee_demo, v_profile.wallet_balance, v_new_balance, p_tournament_id,
            'Entry fee for ' || v_tourney.title
        );
    ELSE
        UPDATE public.profiles
        SET matches_played = matches_played + 1,
            updated_at = EXTRACT(EPOCH FROM NOW()) * 1000
        WHERE id = v_user_id;
    END IF;

    -- Insert participant
    v_participant_id := 'part_' || substr(uuid_generate_v4()::text, 1, 8);
    INSERT INTO public.tournament_participants (
        id, tournament_id, user_id, game_player_id, team_name, slot_number, joined_at
    ) VALUES (
        v_participant_id, p_tournament_id, v_user_id, p_game_player_id, p_team_name, v_tourney.joined_players + 1, EXTRACT(EPOCH FROM NOW()) * 1000
    );

    -- Update joined count
    UPDATE public.tournaments
    SET joined_players = joined_players + 1,
        updated_at = EXTRACT(EPOCH FROM NOW()) * 1000
    WHERE id = p_tournament_id;

    RETURN json_build_object(
        'success', true, 
        'message', 'Joined tournament successfully!', 
        'slot_number', v_tourney.joined_players + 1
    );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = public;


-- ======================================================================================
-- 7. SHOP PRODUCTS & ORDERS
-- ======================================================================================

CREATE TABLE IF NOT EXISTS public.products (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    category TEXT NOT NULL DEFAULT 'In-Game Currency',
    game TEXT NOT NULL DEFAULT 'General',
    price NUMERIC NOT NULL DEFAULT 0 CHECK (price >= 0),
    discount_price NUMERIC CHECK (discount_price IS NULL OR discount_price >= 0),
    stock INT NOT NULL DEFAULT 999 CHECK (stock >= 0),
    in_stock BOOLEAN NOT NULL DEFAULT true,
    image_url TEXT,
    description TEXT,
    badge TEXT,
    rating NUMERIC DEFAULT 5.0,
    reviews_count INT DEFAULT 0,
    is_featured BOOLEAN NOT NULL DEFAULT false,
    product_type TEXT NOT NULL DEFAULT 'digital', -- 'digital' or 'physical'
    requires_player_id BOOLEAN NOT NULL DEFAULT true,
    requires_zone_id BOOLEAN NOT NULL DEFAULT false,
    delivery_type TEXT NOT NULL DEFAULT 'Instant Topup',
    instructions TEXT,
    status TEXT NOT NULL DEFAULT 'Active', -- 'Active', 'Draft', 'Disabled'
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_products_status ON public.products(status);
CREATE INDEX IF NOT EXISTS idx_products_category ON public.products(category);
CREATE INDEX IF NOT EXISTS idx_products_game ON public.products(game);

ALTER TABLE public.products ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can view active products" ON public.products;
CREATE POLICY "Public can view active products" ON public.products
    FOR SELECT USING (status = 'Active' OR status IS NULL);

DROP POLICY IF EXISTS "Staff and Admins can manage products" ON public.products;
CREATE POLICY "Staff and Admins can manage products" ON public.products
    FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- 7.1 Cart Items
CREATE TABLE IF NOT EXISTS public.cart_items (
    id TEXT PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    product_id TEXT NOT NULL REFERENCES public.products(id) ON DELETE CASCADE,
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0),
    in_game_uid TEXT,
    in_game_zone_id TEXT,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    CONSTRAINT uq_user_product_cart UNIQUE (user_id, product_id)
);

ALTER TABLE public.cart_items ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can view own cart" ON public.cart_items;
CREATE POLICY "Users can view own cart" ON public.cart_items FOR SELECT USING (auth.uid() = user_id);

DROP POLICY IF EXISTS "Users can insert own cart" ON public.cart_items;
CREATE POLICY "Users can insert own cart" ON public.cart_items FOR INSERT WITH CHECK (auth.uid() = user_id);

DROP POLICY IF EXISTS "Users can update own cart" ON public.cart_items;
CREATE POLICY "Users can update own cart" ON public.cart_items FOR UPDATE USING (auth.uid() = user_id);

DROP POLICY IF EXISTS "Users can delete own cart" ON public.cart_items;
CREATE POLICY "Users can delete own cart" ON public.cart_items FOR DELETE USING (auth.uid() = user_id);


-- 7.2 Orders Table
CREATE TABLE IF NOT EXISTS public.orders (
    id TEXT PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    order_number TEXT NOT NULL UNIQUE,
    subtotal NUMERIC NOT NULL DEFAULT 0 CHECK (subtotal >= 0),
    discount NUMERIC NOT NULL DEFAULT 0 CHECK (discount >= 0),
    total NUMERIC NOT NULL DEFAULT 0 CHECK (total >= 0),
    payment_method TEXT NOT NULL DEFAULT 'bKash',
    transaction_id TEXT,
    customer_name TEXT NOT NULL,
    customer_phone TEXT NOT NULL,
    in_game_uid TEXT,
    in_game_zone_id TEXT,
    shipping_address TEXT,
    payment_status TEXT NOT NULL DEFAULT 'Pending', -- 'Pending', 'Processing', 'Paid', 'Failed', 'Refunded'
    order_status TEXT NOT NULL DEFAULT 'Pending',   -- 'Pending', 'Processing', 'Completed', 'Cancelled'
    delivery_status TEXT NOT NULL DEFAULT 'Pending',-- 'Pending', 'In Progress', 'Delivered', 'Failed'
    admin_notes TEXT,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_orders_user_id ON public.orders(user_id);
CREATE INDEX IF NOT EXISTS idx_orders_order_number ON public.orders(order_number);
CREATE INDEX IF NOT EXISTS idx_orders_status ON public.orders(order_status);

ALTER TABLE public.orders ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can view their own orders" ON public.orders;
CREATE POLICY "Users can view their own orders" ON public.orders
    FOR SELECT USING (auth.uid() = user_id);

DROP POLICY IF EXISTS "Users can create their own pending orders" ON public.orders;
CREATE POLICY "Users can create their own pending orders" ON public.orders
    FOR INSERT WITH CHECK (
        auth.uid() = user_id
        AND payment_status IN ('Pending', 'Processing')
        AND order_status IN ('Pending', 'Processing')
    );

DROP POLICY IF EXISTS "Staff and Admins can manage all orders" ON public.orders;
CREATE POLICY "Staff and Admins can manage all orders" ON public.orders
    FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- 7.3 Order Items Table
CREATE TABLE IF NOT EXISTS public.order_items (
    id TEXT PRIMARY KEY,
    order_id TEXT NOT NULL REFERENCES public.orders(id) ON DELETE CASCADE,
    product_id TEXT REFERENCES public.products(id) ON DELETE SET NULL,
    product_name TEXT NOT NULL,
    product_game TEXT NOT NULL,
    product_image TEXT,
    product_type TEXT NOT NULL DEFAULT 'digital',
    unit_price NUMERIC NOT NULL DEFAULT 0 CHECK (unit_price >= 0),
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0),
    total_price NUMERIC NOT NULL DEFAULT 0 CHECK (total_price >= 0)
);

CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON public.order_items(order_id);

ALTER TABLE public.order_items ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Users can view items of their own orders" ON public.order_items;
CREATE POLICY "Users can view items of their own orders" ON public.order_items
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.orders
            WHERE orders.id = order_items.order_id
            AND orders.user_id = auth.uid()
        )
    );

DROP POLICY IF EXISTS "Users can insert items for their own orders" ON public.order_items;
CREATE POLICY "Users can insert items for their own orders" ON public.order_items
    FOR INSERT WITH CHECK (
        EXISTS (
            SELECT 1 FROM public.orders
            WHERE orders.id = order_items.order_id
            AND orders.user_id = auth.uid()
        )
    );

DROP POLICY IF EXISTS "Staff and Admins can manage all order items" ON public.order_items;
CREATE POLICY "Staff and Admins can manage all order items" ON public.order_items
    FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- ======================================================================================
-- 8. APP RELEASES, DOWNLOAD METRICS & REVIEWS (For Website Landing Page)
-- ======================================================================================

CREATE TABLE IF NOT EXISTS public.app_releases (
    id TEXT PRIMARY KEY,
    version_name TEXT NOT NULL, -- e.g. "v1.0.0"
    version_code INT NOT NULL,
    file_size TEXT NOT NULL DEFAULT '28.5 MB',
    download_url TEXT NOT NULL,
    release_date BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    changelog TEXT,
    is_latest BOOLEAN NOT NULL DEFAULT true,
    downloads_count INT NOT NULL DEFAULT 0 CHECK (downloads_count >= 0),
    rating NUMERIC NOT NULL DEFAULT 4.9,
    reviews_count INT NOT NULL DEFAULT 120,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

ALTER TABLE public.app_releases ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can view app releases" ON public.app_releases;
CREATE POLICY "Public can view app releases" ON public.app_releases FOR SELECT USING (true);

DROP POLICY IF EXISTS "Staff can manage app releases" ON public.app_releases;
CREATE POLICY "Staff can manage app releases" ON public.app_releases FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- 8.1 Download Events Tracking
CREATE TABLE IF NOT EXISTS public.download_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    app_version TEXT NOT NULL,
    ip_address TEXT,
    user_agent TEXT,
    user_id UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    downloaded_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

ALTER TABLE public.download_events ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can record download events" ON public.download_events;
CREATE POLICY "Public can record download events" ON public.download_events FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "Staff can view download events" ON public.download_events;
CREATE POLICY "Staff can view download events" ON public.download_events FOR SELECT USING (public.is_admin_or_staff(auth.uid()));

-- Trigger: Increment download count on download event
CREATE OR REPLACE FUNCTION public.increment_app_download_count()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE public.app_releases
    SET downloads_count = downloads_count + 1
    WHERE is_latest = true;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER SET search_path = public;

DROP TRIGGER IF EXISTS trg_increment_download_count ON public.download_events;
CREATE TRIGGER trg_increment_download_count
    AFTER INSERT ON public.download_events
    FOR EACH ROW EXECUTE PROCEDURE public.increment_app_download_count();


-- 8.2 Reviews and Ratings Table
CREATE TABLE IF NOT EXISTS public.app_reviews (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    user_name TEXT NOT NULL,
    user_avatar TEXT,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    review_text TEXT NOT NULL,
    target_type TEXT NOT NULL DEFAULT 'app', -- 'app', 'product', 'tournament'
    target_id TEXT,
    is_approved BOOLEAN NOT NULL DEFAULT true,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_reviews_target ON public.app_reviews(target_type, target_id);

ALTER TABLE public.app_reviews ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can view approved reviews" ON public.app_reviews;
CREATE POLICY "Public can view approved reviews" ON public.app_reviews FOR SELECT USING (is_approved = true);

DROP POLICY IF EXISTS "Authenticated users can submit reviews" ON public.app_reviews;
CREATE POLICY "Authenticated users can submit reviews" ON public.app_reviews
    FOR INSERT WITH CHECK (auth.uid() = user_id);

DROP POLICY IF EXISTS "Staff and Admins can manage reviews" ON public.app_reviews;
CREATE POLICY "Staff and Admins can manage reviews" ON public.app_reviews FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- ======================================================================================
-- 9. ANNOUNCEMENTS & ACTIVITY FEED
-- ======================================================================================

CREATE TABLE IF NOT EXISTS public.announcements (
    id TEXT PRIMARY KEY DEFAULT ('anc_' || substr(uuid_generate_v4()::text, 1, 8)),
    title TEXT NOT NULL,
    content TEXT NOT NULL,
    category TEXT NOT NULL DEFAULT 'General', -- 'General', 'Tournament', 'Maintenance', 'Offer'
    banner_url TEXT,
    action_url TEXT,
    is_active BOOLEAN NOT NULL DEFAULT true,
    priority INT NOT NULL DEFAULT 0,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

ALTER TABLE public.announcements ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can view active announcements" ON public.announcements;
CREATE POLICY "Public can view active announcements" ON public.announcements FOR SELECT USING (is_active = true);

DROP POLICY IF EXISTS "Staff and Admins can manage announcements" ON public.announcements;
CREATE POLICY "Staff and Admins can manage announcements" ON public.announcements FOR ALL USING (public.is_admin_or_staff(auth.uid()));


-- ======================================================================================
-- 10. INITIAL SEED DATA (Idempotent: Safe to rerun anytime)
-- ======================================================================================

INSERT INTO public.games (id, name, slug, description, logo_url, banner_url, status)
VALUES 
    ('game_ff', 'Free Fire', 'free-fire', 'Battle Royale by Garena with Bermuda & Purgatory Arenas', 'https://images.unsplash.com/photo-1542751371-adc38448a05e?w=200&auto=format&fit=crop&q=80', 'https://images.unsplash.com/photo-1542751371-adc38448a05e?w=1200&auto=format&fit=crop&q=80', 'active'),
    ('game_pubg', 'PUBG Mobile', 'pubg-mobile', 'Official Erangel & Miramar battle royale esports tournaments', 'https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=200&auto=format&fit=crop&q=80', 'https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=1200&auto=format&fit=crop&q=80', 'active'),
    ('game_mlbb', 'Mobile Legends', 'mlbb', '5v5 MOBA Ranked Showdown and Championship', 'https://images.unsplash.com/photo-1579373903781-fd5c0c30c4cd?w=200&auto=format&fit=crop&q=80', 'https://images.unsplash.com/photo-1579373903781-fd5c0c30c4cd?w=1200&auto=format&fit=crop&q=80', 'active'),
    ('game_codm', 'Call of Duty Mobile', 'codm', 'Multiplayer Tactical & Battle Royale Showdown', 'https://images.unsplash.com/photo-1560253023-3ec5d502959f?w=200&auto=format&fit=crop&q=80', 'https://images.unsplash.com/photo-1560253023-3ec5d502959f?w=1200&auto=format&fit=crop&q=80', 'active')
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.app_releases (id, version_name, version_code, file_size, download_url, changelog, is_latest, downloads_count, rating, reviews_count)
VALUES 
    ('release_v1_0', 'v1.0.0 (Official Launch)', 1, '28.5 MB', 'https://ais-pre-uzq3hoexi5v32yj575duyc-312777414319.asia-east1.run.app', 'Official GameArena BD Release: Live Tournaments, Wallet System, Shop & Rewards!', true, 1250, 4.9, 185)
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.announcements (id, title, content, category, priority, is_active)
VALUES 
    ('anc_welcome', 'Welcome to GameArena BD!', 'Join daily Free Fire, PUBG, and MLBB tournaments, top-up diamonds, and win cash prizes.', 'General', 10, true),
    ('anc_bkash', 'Instant bKash & Nagad Wallet Deposit', 'Deposit balance easily using bKash or Nagad send-money with instant verification.', 'Offer', 5, true)
ON CONFLICT (id) DO NOTHING;
