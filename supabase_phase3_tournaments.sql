-- ====================================================================
-- GAMEARENA BD — PHASE 3: TOURNAMENT CLOUD SYNC & RLS POLICIES
-- ====================================================================

-- 1. GAMES TABLE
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

-- Games RLS
DROP POLICY IF EXISTS "Public can view active games" ON public.games;
CREATE POLICY "Public can view active games" ON public.games
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Staff and Admins can manage games" ON public.games;
CREATE POLICY "Staff and Admins can manage games" ON public.games
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.profiles
            WHERE profiles.id = auth.uid()
            AND profiles.role IN ('super_admin', 'admin', 'staff', 'moderator')
        )
    );

-- 2. TOURNAMENTS TABLE
CREATE TABLE IF NOT EXISTS public.tournaments (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    slug TEXT NOT NULL UNIQUE,
    game_id TEXT REFERENCES public.games(id) ON DELETE SET NULL,
    tournament_type TEXT NOT NULL DEFAULT 'Solo',
    max_players INT NOT NULL DEFAULT 100,
    joined_players INT NOT NULL DEFAULT 0,
    entry_fee_demo NUMERIC DEFAULT 0,
    prize_pool_demo NUMERIC DEFAULT 0,
    start_time BIGINT NOT NULL,
    end_time BIGINT,
    registration_deadline BIGINT,
    status TEXT NOT NULL DEFAULT 'upcoming',
    description TEXT,
    rules TEXT,
    banner_url TEXT,
    room_id TEXT,
    room_password TEXT,
    entry_type TEXT NOT NULL DEFAULT 'free',
    requirements TEXT,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_tournaments_game_id ON public.tournaments(game_id);
CREATE INDEX IF NOT EXISTS idx_tournaments_status ON public.tournaments(status);
CREATE INDEX IF NOT EXISTS idx_tournaments_start_time ON public.tournaments(start_time);

ALTER TABLE public.tournaments ENABLE ROW LEVEL SECURITY;

-- Tournaments RLS
DROP POLICY IF EXISTS "Public can view tournaments" ON public.tournaments;
CREATE POLICY "Public can view tournaments" ON public.tournaments
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Staff and Admins can create and edit tournaments" ON public.tournaments;
CREATE POLICY "Staff and Admins can create and edit tournaments" ON public.tournaments
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.profiles
            WHERE profiles.id = auth.uid()
            AND profiles.role IN ('super_admin', 'admin', 'staff')
        )
    );

-- 3. TOURNAMENT PARTICIPANTS TABLE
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

-- Participants RLS
DROP POLICY IF EXISTS "Public can view participants" ON public.tournament_participants;
CREATE POLICY "Public can view participants" ON public.tournament_participants
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Authenticated users can join tournaments" ON public.tournament_participants;
CREATE POLICY "Authenticated users can join tournaments" ON public.tournament_participants
    FOR INSERT WITH CHECK (
        auth.uid() = user_id
    );

DROP POLICY IF EXISTS "Users can leave upcoming tournaments" ON public.tournament_participants;
CREATE POLICY "Users can leave upcoming tournaments" ON public.tournament_participants
    FOR DELETE USING (
        auth.uid() = user_id
    );

DROP POLICY IF EXISTS "Staff can manage all participants" ON public.tournament_participants;
CREATE POLICY "Staff can manage all participants" ON public.tournament_participants
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.profiles
            WHERE profiles.id = auth.uid()
            AND profiles.role IN ('super_admin', 'admin', 'staff', 'moderator')
        )
    );

-- 4. TOURNAMENT RESULTS TABLE
CREATE TABLE IF NOT EXISTS public.results (
    id TEXT PRIMARY KEY,
    tournament_id TEXT NOT NULL REFERENCES public.tournaments(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    team_id TEXT,
    rank INT,
    score NUMERIC NOT NULL DEFAULT 0,
    kills INT DEFAULT 0,
    result_status TEXT NOT NULL DEFAULT 'pending',
    proof_note TEXT,
    proof_image_url TEXT,
    created_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_results_tour ON public.results(tournament_id);
CREATE INDEX IF NOT EXISTS idx_results_user ON public.results(user_id);

ALTER TABLE public.results ENABLE ROW LEVEL SECURITY;

-- Results RLS
DROP POLICY IF EXISTS "Public can view results" ON public.results;
CREATE POLICY "Public can view results" ON public.results
    FOR SELECT USING (true);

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
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.profiles
            WHERE profiles.id = auth.uid()
            AND profiles.role IN ('super_admin', 'admin', 'staff', 'moderator')
        )
    );

-- 5. TOURNAMENT LIKES TABLE
CREATE TABLE IF NOT EXISTS public.tournament_likes (
    id TEXT PRIMARY KEY,
    tournament_id TEXT NOT NULL REFERENCES public.tournaments(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    created_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    CONSTRAINT uq_tournament_like UNIQUE (tournament_id, user_id)
);

CREATE INDEX IF NOT EXISTS idx_likes_tour_user ON public.tournament_likes(tournament_id, user_id);

ALTER TABLE public.tournament_likes ENABLE ROW LEVEL SECURITY;

-- Likes RLS
DROP POLICY IF EXISTS "Public can view likes" ON public.tournament_likes;
CREATE POLICY "Public can view likes" ON public.tournament_likes
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "Authenticated users can like tournaments" ON public.tournament_likes;
CREATE POLICY "Authenticated users can like tournaments" ON public.tournament_likes
    FOR INSERT WITH CHECK (
        auth.uid() = user_id
    );

DROP POLICY IF EXISTS "Users can unlike tournaments" ON public.tournament_likes;
CREATE POLICY "Users can unlike tournaments" ON public.tournament_likes
    FOR DELETE USING (
        auth.uid() = user_id
    );

-- 6. TOURNAMENT COMMENTS TABLE
CREATE TABLE IF NOT EXISTS public.tournament_comments (
    id TEXT PRIMARY KEY,
    tournament_id TEXT NOT NULL REFERENCES public.tournaments(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    comment TEXT NOT NULL,
    created_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    status TEXT NOT NULL DEFAULT 'active'
);

CREATE INDEX IF NOT EXISTS idx_comments_tour ON public.tournament_comments(tournament_id);
CREATE INDEX IF NOT EXISTS idx_comments_user ON public.tournament_comments(user_id);

ALTER TABLE public.tournament_comments ENABLE ROW LEVEL SECURITY;

-- Comments RLS
DROP POLICY IF EXISTS "Public can view active comments" ON public.tournament_comments;
CREATE POLICY "Public can view active comments" ON public.tournament_comments
    FOR SELECT USING (status = 'active' OR auth.uid() = user_id);

DROP POLICY IF EXISTS "Authenticated users can post comments" ON public.tournament_comments;
CREATE POLICY "Authenticated users can post comments" ON public.tournament_comments
    FOR INSERT WITH CHECK (
        auth.uid() = user_id
    );

DROP POLICY IF EXISTS "Users can edit own comments" ON public.tournament_comments;
CREATE POLICY "Users can edit own comments" ON public.tournament_comments
    FOR UPDATE USING (
        auth.uid() = user_id
    );

DROP POLICY IF EXISTS "Users can delete own comments" ON public.tournament_comments;
CREATE POLICY "Users can delete own comments" ON public.tournament_comments
    FOR DELETE USING (
        auth.uid() = user_id
    );

DROP POLICY IF EXISTS "Staff can moderate all comments" ON public.tournament_comments;
CREATE POLICY "Staff can moderate all comments" ON public.tournament_comments
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.profiles
            WHERE profiles.id = auth.uid()
            AND profiles.role IN ('super_admin', 'admin', 'staff', 'moderator')
        )
    );
