SELECT DISTINCT
       s.student_id,
       s.student_name,
       c.course_name,
       e.enrollment_date,
       COALESCE(p.payment_status, 'NOT PAID') AS payment_status
FROM enrollment e
INNER JOIN student s ON e.student_id = s.student_id
INNER JOIN course  c ON e.course_id = c.course_id
LEFT JOIN  payment p ON e.enrollment_id = p.enrollment_id
WHERE e.status <> 'CANCELLED'
  AND NOT EXISTS (
      SELECT 1
      FROM payment ps
      WHERE ps.enrollment_id = e.enrollment_id
        AND ps.payment_status = 'SUCCESS'
  )
  AND (p.payment_status IN ('PENDING', 'FAILED') OR p.payment_id IS NULL)
ORDER BY s.student_id ASC, e.enrollment_date ASC;
