CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(100),
    city VARCHAR(50)
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_id INT REFERENCES customers(customer_id),
    order_date DATE
);

CREATE TABLE categories (
    category_id INT PRIMARY KEY,
    category_name VARCHAR(50)
);

CREATE TABLE products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(100),
    category_id INT REFERENCES categories(category_id),
    price DECIMAL(10,2)
);

CREATE TABLE order_items (
    item_id INT PRIMARY KEY,
    order_id INT REFERENCES orders(order_id),
    product_id INT REFERENCES products(product_id),
    quantity INT
);

CREATE TABLE suppliers (
    supplier_id INT PRIMARY KEY,
    supplier_name VARCHAR(100)
);

CREATE TABLE product_suppliers (
    product_id INT REFERENCES products(product_id),
    supplier_id INT REFERENCES suppliers(supplier_id),
    PRIMARY KEY (product_id, supplier_id)
);

CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100),
    manager_id INT REFERENCES employees(employee_id)
);


INSERT INTO customers VALUES
(1, 'Arun', 'Chennai'),
(2, 'Priya', 'Coimbatore'),
(3, 'Karthik', 'Madurai'),
(4, 'Divya', 'Salem'),
(5, 'Meena', 'Chennai');

INSERT INTO categories VALUES
(1, 'Electronics'),
(2, 'Clothing'),
(3, 'Books');

INSERT INTO products VALUES
(101, 'Laptop', 1, 55000),
(102, 'Mobile', 1, 25000),
(103, 'T-Shirt', 2, 800),
(104, 'Jeans', 2, 1500),
(105, 'Java Book', 3, 600),
(106, 'SQL Book', 3, 750);

INSERT INTO orders VALUES
(201, 1, '2026-01-10'),
(202, 2, '2026-01-12'),
(203, 1, '2026-01-15'),
(204, 3, '2026-01-18'),
(205, 4, '2026-01-20');

INSERT INTO order_items VALUES
(1, 201, 101, 1),
(2, 201, 105, 2),
(3, 202, 102, 1),
(4, 202, 103, 2),
(5, 203, 106, 3),
(6, 204, 104, 1),
(7, 205, 103, 3);

INSERT INTO suppliers VALUES
(1, 'Tech World'),
(2, 'Fashion Hub'),
(3, 'Book House'),
(4, 'Global Supplies');

INSERT INTO product_suppliers VALUES
(101, 1),
(102, 1),
(103, 2),
(104, 2),
(105, 3),
(106, 3);

INSERT INTO employees VALUES
(1, 'Arun', NULL),
(2, 'Priya', 1),
(3, 'Karthik', 1),
(4, 'Divya', 2),
(5, 'Meena', 2);

-- INNER JOIN
SELECT c.customer_name, o.order_id, o.order_date
FROM customers c
INNER JOIN orders o
ON c.customer_id = o.customer_id;

-- LEFT JOIN
SELECT c.customer_name, o.order_id
FROM customers c
LEFT JOIN orders o
ON c.customer_id = o.customer_id;

-- RIGHT JOIN
SELECT c.customer_name, o.order_id
FROM customers c
RIGHT JOIN orders o
ON c.customer_id = o.customer_id;

-- FULL OUTER JOIN
SELECT c.customer_name, o.order_id
FROM customers c
FULL OUTER JOIN orders o
ON c.customer_id = o.customer_id;

-- SELF JOIN
SELECT e1.employee_name AS Employee, e2.employee_name AS Manager
FROM employees e1
JOIN employees e2
ON e1.manager_id = e2.employee_id;

-- UNION
SELECT product_name AS name
FROM products
UNION
SELECT supplier_name AS name
FROM suppliers;