-- Seed data for Plateful restaurant POS system
-- This file is automatically executed on application startup

-- Insert restaurant
INSERT INTO restaurants (id, name, owner_user_id, timezone, currency, settings_json)
VALUES (1, 'The Golden Spoon', 1, 'America/New_York', 'USD', '{"theme": "classic", "tax_rate": 8.5}')
ON CONFLICT (id) DO NOTHING;

-- Insert superadmin user
-- Password: superadmin123 (BCrypt hash)
INSERT INTO users (id, username, password_hash, role, restaurant_id)
VALUES (1, 'superadmin', '$2a$10$xZ8pqHqGN0nGqSKzKxQg5u6jGN0Z3hVKfJy8zJ6pzqzU5x3tZJ8sO', 'ROLE_SUPERADMIN', 1)
ON CONFLICT (username) DO NOTHING;

-- Insert admin user
-- Password: admin123
INSERT INTO users (id, username, password_hash, role, restaurant_id)
VALUES (2, 'admin', '$2a$10$xZ8pqHqGN0nGqSKzKxQg5u6jGN0Z3hVKfJy8zJ6pzqzU5x3tZJ8sO', 'ROLE_ADMIN', 1)
ON CONFLICT (username) DO NOTHING;

-- Insert waiter user
-- Password: waiter123
INSERT INTO users (id, username, password_hash, role, restaurant_id)
VALUES (3, 'waiter', '$2a$10$9K8Z7X6Y5W4V3U2T1S0R9OeNmLkJiHgFeDcBa9Z8Y7X6W5V4U3T2S1', 'ROLE_WAITER', 1)
ON CONFLICT (username) DO NOTHING;

-- Insert tables
INSERT INTO tables (id, restaurant_id, name, seat_count)
VALUES (1, 1, 'Table 1', 4),
       (2, 1, 'Table 2', 2),
       (3, 1, 'Table 3', 6)
ON CONFLICT (id) DO NOTHING;

-- Insert menu items
INSERT INTO menu_items (id, restaurant_id, name, description, price_cents, category, is_available)
VALUES
    (1, 1, 'Classic Burger', 'Juicy beef patty with lettuce, tomato, and special sauce', 1299, 'Main Course', true),
    (2, 1, 'Caesar Salad', 'Crisp romaine lettuce with parmesan cheese and Caesar dressing', 899, 'Appetizer', true),
    (3, 1, 'Margherita Pizza', 'Fresh mozzarella, tomatoes, and basil on thin crust', 1599, 'Main Course', true),
    (4, 1, 'French Fries', 'Golden crispy fries with sea salt', 499, 'Side', true),
    (5, 1, 'Chocolate Lava Cake', 'Warm chocolate cake with molten center, served with vanilla ice cream', 799, 'Dessert', true),
    (6, 1, 'Grilled Salmon', 'Fresh Atlantic salmon with lemon butter sauce', 2199, 'Main Course', true),
    (7, 1, 'Chicken Wings', 'Spicy buffalo wings with blue cheese dip', 1099, 'Appetizer', true),
    (8, 1, 'Iced Tea', 'Freshly brewed iced tea with lemon', 299, 'Beverage', true)
ON CONFLICT (id) DO NOTHING;

-- Reset sequences to correct values
SELECT setval('restaurants_id_seq', (SELECT MAX(id) FROM restaurants));
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('tables_id_seq', (SELECT MAX(id) FROM tables));
SELECT setval('menu_items_id_seq', (SELECT MAX(id) FROM menu_items));

