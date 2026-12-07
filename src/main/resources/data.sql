-- Demo catalog for a fresh clone. Do not overwrite a database that already has products.
INSERT OR IGNORE INTO categories (name, icon, note)
SELECT 'Laptop', '💻', 'Hiệu năng cho mọi việc'
WHERE NOT EXISTS (SELECT 1 FROM products);

INSERT OR IGNORE INTO products (
    id, category_id, name, price, old_price, description, stock,
    type, icon, badge, rating, reviews
)
SELECT
    1,
    (SELECT id FROM categories WHERE name = 'Laptop'),
    'Xiaomi Book Pro 14 2026 (Ultra X7-358H | 32GB RAM | 1TB SSD)',
    42000000,
    46990000,
    'Laptop cao cấp với màn hình 14 inch, bộ nhớ 32GB và SSD 1TB. Bộ ảnh demo gồm mặt trước, mặt sau và bàn phím.',
    12,
    'laptop', '💻', 'MỚI', 4.9, 28
WHERE NOT EXISTS (SELECT 1 FROM products)
  AND EXISTS (SELECT 1 FROM categories WHERE name = 'Laptop');

INSERT OR IGNORE INTO product_images (product_id, image_url, sort_order)
SELECT 1, '/images/xiaomi-book-pro-14/front.png', 0
WHERE EXISTS (
    SELECT 1 FROM products
    WHERE id = 1 AND name = 'Xiaomi Book Pro 14 2026 (Ultra X7-358H | 32GB RAM | 1TB SSD)'
);

INSERT OR IGNORE INTO product_images (product_id, image_url, sort_order)
SELECT 1, '/images/xiaomi-book-pro-14/back.png', 1
WHERE EXISTS (
    SELECT 1 FROM products
    WHERE id = 1 AND name = 'Xiaomi Book Pro 14 2026 (Ultra X7-358H | 32GB RAM | 1TB SSD)'
);

INSERT OR IGNORE INTO product_images (product_id, image_url, sort_order)
SELECT 1, '/images/xiaomi-book-pro-14/keyboard.png', 2
WHERE EXISTS (
    SELECT 1 FROM products
    WHERE id = 1 AND name = 'Xiaomi Book Pro 14 2026 (Ultra X7-358H | 32GB RAM | 1TB SSD)'
);
