# Day 23 – AI Usage and Validation Log

## Objective
Use AI tools to generate Java Stream pipelines and SQL queries, validate their correctness, identify potential mistakes, and improve the generated code.

## AI Tools Used
- GitHub Copilot
- Antigravity IDE

# Part 1 – Java Stream Validation

## Practical 1: Filter and Sort Products

**Task:** Filter electronic products that are in stock and cost more than ₹1,000. Sort by price in ascending order.

**Methods Used:**
- `filter()`
- `sorted()`
- `Comparator.comparingDouble()`
- `collect()`

**Validation:**
- Category filtering – Passed
- Stock filtering – Passed
- Price filtering – Passed
- Sorting – Passed

**Improvement:** Used `"Electronics".equals(p.category)` for null-safe string comparison.

**Expected Output:**
- Keyboard – ₹1,500
- Laptop – ₹55,000

**Status:** Validated successfully.

## Practical 2: Group and Count Products

**Task:** Group products by category and count the number of products in each category.

**Methods Used:**
- `Collectors.groupingBy()`
- `Collectors.counting()`
- `Map<String, Long>`

**Validation:**
- Category grouping – Passed
- Product counting – Passed
- Map storage – Passed
- Output verification – Passed

**Expected Output:**
- Electronics – 4
- Furniture – 2

**Status:** Validated successfully.

## Practical 3: Average Price by Category

**Task:** Calculate the average product price for each category.

**Methods Used:**
- `Collectors.groupingBy()`
- `Collectors.averagingDouble()`
- `Map<String, Double>`

**Validation:**
- Category grouping – Passed
- Average calculation – Passed
- Map storage – Passed
- Output verification – Passed

**Expected Output:**
- Electronics – ₹17,325
- Furniture – ₹5,750

**Status:** Validated successfully.

# Part 2 – SQL AI Validation

## Test Dataset

Created two PostgreSQL tables:
- `ai_customers`
- `ai_orders`

Inserted five customers and five orders to validate AI-generated SQL reports.

## Practical 1: Customer Order Report

**Task:** Display customer details along with their order information.

**SQL Concepts:**
- INNER JOIN
- ORDER BY

**Validation:**
- Correct customer and order matching – Passed
- JOIN condition – Passed
- Sorting – Passed

**Expected Result:** 5 matching order records.

**Status:** Validated successfully.

## Practical 2: Customers Without Orders

**Task:** Identify customers who have not placed any orders.

**SQL Concepts:**
- LEFT JOIN
- IS NULL

**Validation:**
- All customers retained – Passed
- Customers without orders identified – Passed
- NULL filtering – Passed

**Expected Result:**
- Rahul – Madurai

**Status:** Validated successfully.

## Practical 3: Completed Order Revenue Report

**Task:** Calculate the total completed order amount for each customer and display customers whose completed order total exceeds ₹5,000.

**SQL Concepts:**
- INNER JOIN
- WHERE
- GROUP BY
- HAVING
- SUM()

**Validation:**
- Completed orders filtered correctly – Passed
- Grouping by customer – Passed
- Revenue calculation – Passed
- HAVING condition – Passed

**Expected Result:**
- Arun – ₹7,000
- Divya – ₹6,000

**Status:** Validated successfully.

## AI Validation and Corrections

1. Checked JOIN types to ensure customers without orders are not accidentally excluded when a LEFT JOIN is required.
2. Checked that all non-aggregated selected columns are included in GROUP BY.
3. Verified that WHERE filters individual rows before grouping.
4. Verified that HAVING filters aggregated results after grouping.
5. Compared query results with manually calculated expected values.

## Conclusion

Completed three Java Stream practicals and three SQL reporting practicals using AI-assisted code generation.

All final outputs were checked against known expected results. Corrections and improvements were documented to ensure correctness and readability.