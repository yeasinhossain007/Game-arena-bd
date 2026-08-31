-- ====================================================================
-- GAMEARENA BD — PHASE 4: SHOP & ORDERS CLOUD SYNC & RLS POLICIES
-- ====================================================================

-- 1. PRODUCTS TABLE
CREATE TABLE IF NOT EXISTS public.products (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    category TEXT NOT NULL DEFAULT 'In-Game Currency',
    game TEXT NOT NULL DEFAULT 'General',
    price NUMERIC NOT NULL DEFAULT 0,
    discount_price NUMERIC,
    stock INT NOT NULL DEFAULT 999,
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
    status TEXT NOT NULL DEFAULT 'Active', -- 'Active', 'Draft', 'Disabled', 'Out of Stock'
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_products_status ON public.products(status);
CREATE INDEX IF NOT EXISTS idx_products_category ON public.products(category);
CREATE INDEX IF NOT EXISTS idx_products_game ON public.products(game);
CREATE INDEX IF NOT EXISTS idx_products_is_featured ON public.products(is_featured);

ALTER TABLE public.products ENABLE ROW LEVEL SECURITY;

-- Products RLS Policies
DROP POLICY IF EXISTS "Public can view active products" ON public.products;
CREATE POLICY "Public can view active products" ON public.products
    FOR SELECT USING (status = 'Active' OR status IS NULL);

DROP POLICY IF EXISTS "Staff and Admins can view all products" ON public.products;
CREATE POLICY "Staff and Admins can view all products" ON public.products
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.profiles
            WHERE profiles.id::text = auth.uid()::text
            AND profiles.role IN ('super_admin', 'admin', 'staff', 'moderator')
        )
    );

DROP POLICY IF EXISTS "Staff and Admins can insert and manage products" ON public.products;
CREATE POLICY "Staff and Admins can insert and manage products" ON public.products
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.profiles
            WHERE profiles.id::text = auth.uid()::text
            AND profiles.role IN ('super_admin', 'admin', 'staff')
        )
    );


-- 2. CART ITEMS TABLE
CREATE TABLE IF NOT EXISTS public.cart_items (
    id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    product_id TEXT NOT NULL REFERENCES public.products(id) ON DELETE CASCADE,
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0),
    in_game_uid TEXT,
    in_game_zone_id TEXT,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    CONSTRAINT uq_user_product_cart UNIQUE (user_id, product_id)
);

CREATE INDEX IF NOT EXISTS idx_cart_items_user_id ON public.cart_items(user_id);
CREATE INDEX IF NOT EXISTS idx_cart_items_product_id ON public.cart_items(product_id);

ALTER TABLE public.cart_items ENABLE ROW LEVEL SECURITY;

-- Cart Items RLS Policies (strictly user-owned)
DROP POLICY IF EXISTS "Users can view their own cart items" ON public.cart_items;
CREATE POLICY "Users can view their own cart items" ON public.cart_items
    FOR SELECT USING (auth.uid()::text = user_id::text);

DROP POLICY IF EXISTS "Users can insert their own cart items" ON public.cart_items;
CREATE POLICY "Users can insert their own cart items" ON public.cart_items
    FOR INSERT WITH CHECK (auth.uid()::text = user_id::text);

DROP POLICY IF EXISTS "Users can update their own cart items" ON public.cart_items;
CREATE POLICY "Users can update their own cart items" ON public.cart_items
    FOR UPDATE USING (auth.uid()::text = user_id::text);

DROP POLICY IF EXISTS "Users can delete their own cart items" ON public.cart_items;
CREATE POLICY "Users can delete their own cart items" ON public.cart_items
    FOR DELETE USING (auth.uid()::text = user_id::text);


-- 3. ORDERS TABLE
CREATE TABLE IF NOT EXISTS public.orders (
    id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    order_number TEXT NOT NULL UNIQUE,
    subtotal NUMERIC NOT NULL DEFAULT 0,
    discount NUMERIC NOT NULL DEFAULT 0,
    total NUMERIC NOT NULL DEFAULT 0,
    payment_method TEXT NOT NULL DEFAULT 'bKash',
    transaction_id TEXT,
    customer_name TEXT NOT NULL,
    customer_phone TEXT NOT NULL,
    in_game_uid TEXT,
    in_game_zone_id TEXT,
    shipping_address TEXT,
    payment_status TEXT NOT NULL DEFAULT 'Pending', -- 'Pending', 'Processing', 'Paid', 'Refunded', 'Failed'
    order_status TEXT NOT NULL DEFAULT 'Pending',   -- 'Pending', 'Processing', 'Completed', 'Cancelled'
    delivery_status TEXT NOT NULL DEFAULT 'Pending',-- 'Pending', 'In Progress', 'Delivered', 'Failed'
    admin_notes TEXT,
    created_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000,
    updated_at BIGINT DEFAULT EXTRACT(EPOCH FROM NOW()) * 1000
);

CREATE INDEX IF NOT EXISTS idx_orders_user_id ON public.orders(user_id);
CREATE INDEX IF NOT EXISTS idx_orders_order_number ON public.orders(order_number);
CREATE INDEX IF NOT EXISTS idx_orders_status ON public.orders(order_status);
CREATE INDEX IF NOT EXISTS idx_orders_created_at ON public.orders(created_at);

ALTER TABLE public.orders ENABLE ROW LEVEL SECURITY;

-- Orders RLS Policies
-- Privacy Rule: Customer phone, payment transaction ID, and address are restricted exclusively to owner and admin/staff
DROP POLICY IF EXISTS "Users can view their own orders" ON public.orders;
CREATE POLICY "Users can view their own orders" ON public.orders
    FOR SELECT USING (auth.uid()::text = user_id::text);

DROP POLICY IF EXISTS "Users can create their own pending orders" ON public.orders;
CREATE POLICY "Users can create their own pending orders" ON public.orders
    FOR INSERT WITH CHECK (
        auth.uid()::text = user_id::text
        AND order_status IN ('Pending', 'Processing')
        AND payment_status IN ('Pending', 'Processing')
    );

DROP POLICY IF EXISTS "Staff and Admins can view all orders" ON public.orders;
CREATE POLICY "Staff and Admins can view all orders" ON public.orders
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.profiles
            WHERE profiles.id::text = auth.uid()::text
            AND profiles.role IN ('super_admin', 'admin', 'staff', 'moderator')
        )
    );

DROP POLICY IF EXISTS "Staff and Admins can update and manage orders" ON public.orders;
CREATE POLICY "Staff and Admins can update and manage orders" ON public.orders
    FOR UPDATE USING (
        EXISTS (
            SELECT 1 FROM public.profiles
            WHERE profiles.id::text = auth.uid()::text
            AND profiles.role IN ('super_admin', 'admin', 'staff')
        )
    );


-- 4. ORDER ITEMS TABLE
CREATE TABLE IF NOT EXISTS public.order_items (
    id TEXT PRIMARY KEY,
    order_id TEXT NOT NULL REFERENCES public.orders(id) ON DELETE CASCADE,
    product_id TEXT NOT NULL REFERENCES public.products(id) ON DELETE SET NULL,
    product_name TEXT NOT NULL,
    product_game TEXT NOT NULL,
    product_image TEXT,
    product_type TEXT NOT NULL DEFAULT 'digital',
    unit_price NUMERIC NOT NULL DEFAULT 0,
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0),
    total_price NUMERIC NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON public.order_items(order_id);
CREATE INDEX IF NOT EXISTS idx_order_items_product_id ON public.order_items(product_id);

ALTER TABLE public.order_items ENABLE ROW LEVEL SECURITY;

-- Order Items RLS Policies
DROP POLICY IF EXISTS "Users can view items of their own orders" ON public.order_items;
CREATE POLICY "Users can view items of their own orders" ON public.order_items
    FOR SELECT USING (
        EXISTS (
            SELECT 1 FROM public.orders
            WHERE orders.id = order_items.order_id
            AND orders.user_id::text = auth.uid()::text
        )
    );

DROP POLICY IF EXISTS "Users can insert items for their own orders" ON public.order_items;
CREATE POLICY "Users can insert items for their own orders" ON public.order_items
    FOR INSERT WITH CHECK (
        EXISTS (
            SELECT 1 FROM public.orders
            WHERE orders.id = order_items.order_id
            AND orders.user_id::text = auth.uid()::text
        )
    );

DROP POLICY IF EXISTS "Staff and Admins can view all order items" ON public.order_items;
CREATE POLICY "Staff and Admins can view all order items" ON public.order_items
    FOR ALL USING (
        EXISTS (
            SELECT 1 FROM public.profiles
            WHERE profiles.id::text = auth.uid()::text
            AND profiles.role IN ('super_admin', 'admin', 'staff', 'moderator')
        )
    );
