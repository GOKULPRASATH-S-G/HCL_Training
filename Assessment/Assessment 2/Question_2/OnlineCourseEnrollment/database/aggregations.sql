-- A. Generate a course-wise enrollment report using GROUP BY and COUNT()
SELECT c.course_id,
       c.course_name,
       c.category,
       c.course_fee,
       COUNT(e.enrollment_id) AS total_enrollments
FROM course c
LEFT JOIN enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name, c.category, c.course_fee
ORDER BY total_enrollments DESC, c.course_id ASC;

-- B. Display courses having more than three enrollments using HAVING
SELECT c.course_id,
       c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments
FROM course c
INNER JOIN enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3
ORDER BY total_enrollments DESC, c.course_id ASC;

-- C. Calculate total revenue collected from successful payments using SUM()
SELECT COUNT(payment_id)          AS successful_payment_count,
       COALESCE(SUM(amount), 0)   AS total_successful_revenue
FROM payment
WHERE payment_status = 'SUCCESS';
