-- DDL for creating tables (PostgreSQL compatible)

CREATE TABLE product (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    description VARCHAR(255),
    price DOUBLE PRECISION,
    quantity INT
);

CREATE TABLE "order" (
    id BIGSERIAL PRIMARY KEY,
    customer_name VARCHAR(255)
);

CREATE TABLE order_products (
    order_id BIGINT NOT NULL,
    products_id BIGINT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES "order"(id),
    FOREIGN KEY (products_id) REFERENCES product(id)
);

-- DML for inserting data

INSERT INTO product (name, description, price, quantity) VALUES ('Laptop', 'A powerful laptop', 1200.00, 10);
INSERT INTO product (name, description, price, quantity) VALUES ('Mouse', 'A wireless mouse', 25.00, 50);
INSERT INTO product (name, description, price, quantity) VALUES ('Keyboard', 'A mechanical keyboard', 75.00, 30);

-- Insert an order for 'John Doe'
-- This order will have ID 1 because it's the first one.
INSERT INTO "order" (customer_name) VALUES ('John Doe');

-- Associate the first two products (IDs 1 and 2) with the first order (ID 1)
INSERT INTO order_products (order_id, products_id) VALUES (1, 1); -- Laptop for John Doe
INSERT INTO order_products (order_id, products_id) VALUES (1, 2); -- Mouse for John Doe
