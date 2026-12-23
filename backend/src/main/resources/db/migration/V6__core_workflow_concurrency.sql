-- Prevent duplicate points posting for the same user and business event.
-- Application-level checks remain for friendly idempotent responses; this
-- database constraint is the final protection under concurrent requests.
SET @points_ledger_unique_exists = (
    SELECT COUNT(*)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'PointsLedger'
      AND index_name = 'UK_POINTS_LEDGER_BIZ'
);

SET @points_ledger_unique_sql = IF(
    @points_ledger_unique_exists = 0,
    'ALTER TABLE PointsLedger ADD UNIQUE KEY UK_POINTS_LEDGER_BIZ (UserID, BizType, BizID)',
    'SELECT 1'
);

PREPARE points_ledger_unique_stmt FROM @points_ledger_unique_sql;
EXECUTE points_ledger_unique_stmt;
DEALLOCATE PREPARE points_ledger_unique_stmt;
