-- Core resident login account table.
-- The original remote database already contained this table, but a fresh local
-- Docker database only had the resident-domain tables and therefore could not
-- persist registrations.
CREATE TABLE IF NOT EXISTS `User` (
    UserID BIGINT NOT NULL AUTO_INCREMENT,
    UserName VARCHAR(255) NOT NULL,
    Password VARCHAR(255) NOT NULL,
    UserPhone VARCHAR(50) NULL,
    CreatedTime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    Avatar VARCHAR(512) NULL DEFAULT 'https://first-tekcub.oss-cn-shanghai.aliyuncs.com/Avatar/e6fc3672-f78c-4328-b93d-124f38a3aa35.jpg',
    PRIMARY KEY (UserID),
    UNIQUE KEY UK_USER_USERNAME (UserName),
    UNIQUE KEY UK_USER_PHONE (UserPhone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
