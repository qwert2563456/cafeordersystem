-- =========================================
-- 8.1 学習用初期データ
-- =========================================

INSERT INTO training_status (id,message)
	VALUES (1,'オンラインカフェのDB初期化が完了しました')
    ON CONFLICT (id) DO NOTHING;
	
-- =========================================
-- 8.2 学習用ユーザー
-- =========================================

INSERT INTO app_users (
    username,
    email,
    password_hash,
    role,
    enabled
)
VALUES (
    'testcustomer',
    'customer@example.invalid',
    'NOT_A_VALID_PASSWORD_HASH',
    'CUSTOMER',
    false
)
ON CONFLICT (username) DO NOTHING;


INSERT INTO app_users (
    username,
    email,
    password_hash,
    role,
    enabled
)
VALUES (
    'testadmin',
    'admin@example.invalid',
    'NOT_A_VALID_PASSWORD_HASH',
    'ADMIN',
    false
)
ON CONFLICT (username) DO NOTHING;



-- =========================================
-- 8.5 初期商品データ
-- =========================================
INSERT INTO products (
    name,
    description,
    price,
    category,
    active
)
VALUES
(
    'ブレンドコーヒー',
    '香り豊かな定番のブレンドコーヒーです。',
    350.00,
    'DRINK',
    true
),
(
    'カフェラテ',
    'エスプレッソとミルクを組み合わせたカフェラテです。',
    400.00,
    'DRINK',
    true
),
(
    '紅茶',
    'すっきりとした味わいの紅茶です。',
    300.00,
    'DRINK',
    true
),
(
    'チーズケーキ',
    '濃厚でなめらかなチーズケーキです。',
    450.00,
    'FOOD',
    true
),
(
    'チョコレートマフィン',
    'チョコレートの風味を楽しめるマフィンです。',
    380.00,
    'FOOD',
    true
)
ON CONFLICT (name) DO NOTHING;

-- 8.10 初期商品の画像パス
UPDATE products AS product
SET image_path = '/images/products/' || seed.filename
FROM (VALUES
    ('ブレンドコーヒー', 'blend-coffee.jpeg'),
    ('カフェラテ', 'cafe-latte.jpeg'),
    ('紅茶', 'tea.jpeg'),
    ('チーズケーキ', 'cheesecake.jpeg'),
    ('チョコレートマフィン', 'chocolate-muffin.jpeg')
) AS seed(name, filename)
WHERE product.name = seed.name AND product.image_path IS NULL;
