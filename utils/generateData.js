const { faker}  = require('@faker-js/faker');

const N = 100; // Number of customers
const M = 10_000; // Number of orders
const P = 50; // Number of products

// Generate customers
for (let i = 1; i <= N; i++) {
    console.log(`INSERT INTO customers (id, name) VALUES (${i}, '${faker.name.fullName()}');`);
}

// Generate products
for (let i = 1; i <= P; i++) {
    console.log(`INSERT INTO products (id, description) VALUES (${i}, '${faker.commerce.productName()} - ${faker.commerce.productDescription()}');`);
}

// Generate orders
for (let i = 1; i <= M; i++) {
    const customerId = Math.ceil(Math.random() * N);
    console.log(`INSERT INTO orders (id, description, customer_id) VALUES (${i}, 'Order #${i}', ${customerId});`);
}

// Generate order-products relationships (each order has 1-5 products)
for (let orderId = 1; orderId <= M; orderId++) {
    const numProducts = Math.floor(Math.random() * 5) + 1; // 1 to 5 products per order
    const usedProducts = new Set();
    
    for (let j = 0; j < numProducts; j++) {
        let productId;
        do {
            productId = Math.ceil(Math.random() * P);
        } while (usedProducts.has(productId));
        
        usedProducts.add(productId);
        console.log(`INSERT INTO order_products (order_id, product_id) VALUES (${orderId}, ${productId});`);
    }
}
