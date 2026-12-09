-- Bank Transfer Lab

-- 1. Successful transaction using COMMIT

BEGIN;

UPDATE bank_accounts
SET balance = balance - 2000
WHERE account_id = 101;

UPDATE bank_accounts
SET balance = balance + 2000
WHERE account_id = 102;

COMMIT;


-- 2. Failed transaction using ROLLBACK

BEGIN;

UPDATE bank_accounts
SET balance = balance - 3000
WHERE account_id = 101;

ROLLBACK;


-- 3. Transaction using SAVEPOINT

BEGIN;

UPDATE bank_accounts
SET balance = balance - 1000
WHERE account_id = 101;

SAVEPOINT after_withdrawal;

UPDATE bank_accounts
SET balance = balance + 1000
WHERE account_id = 102;

ROLLBACK TO SAVEPOINT after_withdrawal;

COMMIT;


-- 4. Row-level locking using SELECT FOR UPDATE

BEGIN;

SELECT *
FROM bank_accounts
WHERE account_id = 101
FOR UPDATE;

COMMIT;


-- 5. Check final account balances

SELECT *
FROM bank_accounts
ORDER BY account_id;
