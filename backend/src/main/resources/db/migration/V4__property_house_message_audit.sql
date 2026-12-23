-- 生产化补齐：房屋主数据、站内通知、操作审计，并给既有住户/家庭档案增加 HouseID 关联。

CREATE TABLE IF NOT EXISTS PropertyHouse (
    HouseID BIGINT NOT NULL AUTO_INCREMENT,
    AreaID BIGINT NULL,
    BuildingName VARCHAR(128) NOT NULL,
    UnitName VARCHAR(64) NOT NULL,
    RoomNumber VARCHAR(64) NOT NULL,
    HouseType VARCHAR(64) NULL,
    Enabled BIT(1) NOT NULL DEFAULT b'1',
    CreatedAt TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UpdatedAt TIMESTAMP(6) NULL,
    PRIMARY KEY (HouseID),
    UNIQUE KEY UK_PROPERTY_HOUSE_LOCATION (AreaID, BuildingName, UnitName, RoomNumber),
    INDEX IDX_PROPERTY_HOUSE_ENABLED (Enabled, CreatedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS NotificationMessage (
    MessageID BIGINT NOT NULL AUTO_INCREMENT,
    ReceiverID BIGINT NOT NULL,
    MessageType VARCHAR(64) NOT NULL,
    Title VARCHAR(128) NOT NULL,
    Content VARCHAR(1024) NOT NULL,
    BizType VARCHAR(64) NULL,
    BizID BIGINT NULL,
    ReadFlag BIT(1) NOT NULL DEFAULT b'0',
    CreatedAt TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ReadAt TIMESTAMP(6) NULL,
    PRIMARY KEY (MessageID),
    INDEX IDX_NOTIFICATION_RECEIVER (ReceiverID, ReadFlag, CreatedAt),
    INDEX IDX_NOTIFICATION_BIZ (BizType, BizID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS OperationAuditLog (
    AuditID BIGINT NOT NULL AUTO_INCREMENT,
    OperatorID BIGINT NULL,
    ActionType VARCHAR(64) NOT NULL,
    BizType VARCHAR(64) NOT NULL,
    BizID BIGINT NULL,
    BeforeState VARCHAR(128) NULL,
    AfterState VARCHAR(128) NULL,
    Remark VARCHAR(1024) NULL,
    CreatedAt TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (AuditID),
    INDEX IDX_AUDIT_OPERATOR (OperatorID, CreatedAt),
    INDEX IDX_AUDIT_BIZ (BizType, BizID, CreatedAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET @house_binding_house_id_missing = (
    SELECT COUNT(1)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'HouseBindingApplication'
      AND COLUMN_NAME = 'HouseID'
);
SET @house_binding_house_id_sql = IF(
    @house_binding_house_id_missing = 0,
    'ALTER TABLE HouseBindingApplication ADD COLUMN HouseID BIGINT NULL AFTER ResidentID',
    'SELECT 1'
);
PREPARE house_binding_house_id_stmt FROM @house_binding_house_id_sql;
EXECUTE house_binding_house_id_stmt;
DEALLOCATE PREPARE house_binding_house_id_stmt;

SET @house_binding_house_index_missing = (
    SELECT COUNT(1)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'HouseBindingApplication'
      AND INDEX_NAME = 'IDX_HOUSE_BINDING_HOUSE'
);
SET @house_binding_house_index_sql = IF(
    @house_binding_house_index_missing = 0,
    'ALTER TABLE HouseBindingApplication ADD INDEX IDX_HOUSE_BINDING_HOUSE (HouseID)',
    'SELECT 1'
);
PREPARE house_binding_house_index_stmt FROM @house_binding_house_index_sql;
EXECUTE house_binding_house_index_stmt;
DEALLOCATE PREPARE house_binding_house_index_stmt;

SET @household_house_id_missing = (
    SELECT COUNT(1)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'Household'
      AND COLUMN_NAME = 'HouseID'
);
SET @household_house_id_sql = IF(
    @household_house_id_missing = 0,
    'ALTER TABLE Household ADD COLUMN HouseID BIGINT NULL AFTER AreaID',
    'SELECT 1'
);
PREPARE household_house_id_stmt FROM @household_house_id_sql;
EXECUTE household_house_id_stmt;
DEALLOCATE PREPARE household_house_id_stmt;

SET @household_house_index_missing = (
    SELECT COUNT(1)
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'Household'
      AND INDEX_NAME = 'UK_HOUSEHOLD_HOUSE'
);
SET @household_house_index_sql = IF(
    @household_house_index_missing = 0,
    'ALTER TABLE Household ADD UNIQUE KEY UK_HOUSEHOLD_HOUSE (HouseID)',
    'SELECT 1'
);
PREPARE household_house_index_stmt FROM @household_house_index_sql;
EXECUTE household_house_index_stmt;
DEALLOCATE PREPARE household_house_index_stmt;
