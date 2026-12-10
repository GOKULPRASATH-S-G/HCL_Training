-- PART 1: CREATE TABLES

CREATE TABLE ai_customers (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(100),
    city VARCHAR(50)
);

CREATE TABLE ai_orders (
    order_id INT PRIMARY KEY,
    customer_id INT,
    order_amount DECIMAL(10,2),
    order_status VARCHAR(30),
    FOREIGN KEY (customer_id)
        REFERENCES ai_customers(customer_id)
);


-- PART 2: INSERT SAMPLE DATA

INSERT INTO ai_customers VALUES
(1, 'Arun', 'Chennai'),
(2, 'Priya', 'Bangalore'),
(3, 'Karthik', 'Coimbatore'),
(4, 'Divya', 'Chennai'),
(5, 'Rahul', 'Madurai');

INSERT INTO ai_orders VALUES
(101, 1, 5000, 'Completed'),
(102, 2, 3000, 'Pending'),
(103, 1, 2000, 'Completed'),
(104, 3, 4500, 'Cancelled'),
(105, 4, 6000, 'Completed');


-- PART 3: VERIFY SAMPLE DATA

SELECT * FROM ai_customers;

SELECT * FROM ai_orders;


-- ==========================================
-- PRACTICAL 1: CUSTOMER ORDER REPORT
-- INNER JOIN
-- ==========================================

SELECT
    c.customer_name,
    c.city,
    o.order_id,
    o.order_amount,
    o.order_status
FROM ai_customers c
INNER JOIN ai_orders o
    ON c.customer_id = o.customer_id
ORDER BY c.customer_name ASC;


-- Expected: 5 records


-- ==========================================
-- PRACTICAL 2: CUSTOMERS WITHOUT ORDERS
-- LEFT JOIN
-- ==========================================

SELECT
    c.customer_id,
    c.customer_name,
    c.city
FROM ai_customers c
LEFT JOIN ai_orders o
    ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL;


-- Expected:
-- Rahul | Madurai


-- ==========================================
-- PRACTICAL 3: COMPLETED ORDER REVENUE
-- GROUP BY, WHERE AND HAVING
-- ==========================================

SELECT
    c.customer_name,
    SUM(o.order_amount) AS total_completed_amount
FROM ai_customers c
INNER JOIN ai_orders o
    ON c.customer_id = o.customer_id
WHERE o.order_status = 'Completed'
GROUP BY c.customer_id, c.customer_name
HAVING SUM(o.order_amount) > 5000
ORDER BY total_completed_amount DESC;


-- Expected:
-- Arun  | 7000
-- Divya | 6000


-- ==========================================
-- FINAL VALIDATION
-- ==========================================

SELECT
    COUNT(*) AS total_customers
FROM ai_customers;

SELECT
    COUNT(*) AS total_orders
FROM ai_orders;
