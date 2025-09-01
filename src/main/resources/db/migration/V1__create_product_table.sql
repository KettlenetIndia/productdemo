-- Products table
CREATE TABLE products (
                          id SERIAL  PRIMARY KEY,
                          title VARCHAR(255) NOT NULL,
                          vendor VARCHAR(100) NOT NULL
);
-- Variants table
CREATE TABLE variants (
                          id SERIAL PRIMARY KEY,
                          product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
                          title VARCHAR(100) NOT NULL,
                          price DECIMAL(10,2) NOT NULL,
                          featured_image JSONB
);
