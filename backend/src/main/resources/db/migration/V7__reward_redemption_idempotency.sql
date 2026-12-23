SET @request_id_column_exists = (
    SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'RewardRedemption' AND column_name = 'RequestID'
);
SET @add_request_id_column_sql = IF(
    @request_id_column_exists = 0,
    'ALTER TABLE RewardRedemption ADD COLUMN RequestID VARCHAR(64) NULL AFTER RewardID',
    'SELECT 1'
);
PREPARE add_request_id_column_stmt FROM @add_request_id_column_sql;
EXECUTE add_request_id_column_stmt;
DEALLOCATE PREPARE add_request_id_column_stmt;

UPDATE RewardRedemption SET RequestID = CONCAT('legacy-', RedemptionID)
WHERE RequestID IS NULL OR RequestID = '';
ALTER TABLE RewardRedemption MODIFY COLUMN RequestID VARCHAR(64) NOT NULL;

SET @request_id_index_exists = (
    SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE() AND table_name = 'RewardRedemption'
      AND index_name = 'UK_REWARD_REDEMPTION_REQUEST'
);
SET @add_request_id_index_sql = IF(
    @request_id_index_exists = 0,
    'ALTER TABLE RewardRedemption ADD UNIQUE KEY UK_REWARD_REDEMPTION_REQUEST (UserID, RequestID)',
    'SELECT 1'
);
PREPARE add_request_id_index_stmt FROM @add_request_id_index_sql;
EXECUTE add_request_id_index_stmt;
DEALLOCATE PREPARE add_request_id_index_stmt;
