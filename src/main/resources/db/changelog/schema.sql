-- Create customer table
CREATE TABLE customers (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(255) NOT NULL
);

-- Create index on customer name for search performance
CREATE INDEX idx_customer_name ON customers (name);

-- Create order table
CREATE TABLE orders (
                         id BIGSERIAL PRIMARY KEY,
                         description VARCHAR(255) NOT NULL,
                         customer_id BIGINT NOT NULL,
                         CONSTRAINT fk_customer FOREIGN KEY (customer_id) REFERENCES customers (id)
);

-- Create index on orders.customer_id for join performance
CREATE INDEX idx_order_customer_id ON orders (customer_id);
