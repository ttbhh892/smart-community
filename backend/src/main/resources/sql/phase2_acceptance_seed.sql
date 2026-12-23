-- Phase 2 local acceptance data. Password for all three accounts: 123456
-- This script is idempotent and is intended for local development only.

SET @password_hash = '$2a$10$BDmDIjh0HtJ30XQQqKYm/.lYeD83uWdjw5wuqWTgTaoP.7K0QyL0W';

INSERT INTO `User` (UserName, Password, UserPhone)
VALUES ('accept_resident_a', @password_hash, '13910000001')
ON DUPLICATE KEY UPDATE Password = VALUES(Password), UserName = VALUES(UserName);

INSERT INTO `User` (UserName, Password, UserPhone)
VALUES ('accept_resident_b', @password_hash, '13910000002')
ON DUPLICATE KEY UPDATE Password = VALUES(Password), UserName = VALUES(UserName);

SET @resident_a = (SELECT UserID FROM `User` WHERE UserPhone = '13910000001');
SET @resident_b = (SELECT UserID FROM `User` WHERE UserPhone = '13910000002');

UPDATE Admin
SET AdminName = 'accept_admin', Password = @password_hash, UserType = 1
WHERE AdminPhone = '13910000000';

INSERT INTO Admin (AdminName, AdminPhone, Password, UserType, AdminAddress, CreatedTime)
SELECT 'accept_admin', '13910000000', @password_hash, 1, '第二阶段验收物业中心', NOW(6)
WHERE NOT EXISTS (SELECT 1 FROM Admin WHERE AdminPhone = '13910000000');

SET @admin_id = (SELECT AdminID FROM Admin WHERE AdminPhone = '13910000000' ORDER BY AdminID LIMIT 1);

INSERT INTO PropertyHouse (AreaID, BuildingName, UnitName, RoomNumber, HouseType, Enabled)
SELECT NULL, '验收花园1栋', '1单元', '101', '两室一厅', b'1'
WHERE NOT EXISTS (
    SELECT 1 FROM PropertyHouse
    WHERE BuildingName = '验收花园1栋' AND UnitName = '1单元' AND RoomNumber = '101'
);

INSERT INTO PropertyHouse (AreaID, BuildingName, UnitName, RoomNumber, HouseType, Enabled)
SELECT NULL, '验收花园2栋', '2单元', '202', '三室一厅', b'1'
WHERE NOT EXISTS (
    SELECT 1 FROM PropertyHouse
    WHERE BuildingName = '验收花园2栋' AND UnitName = '2单元' AND RoomNumber = '202'
);

SET @house_a = (
    SELECT HouseID FROM PropertyHouse
    WHERE BuildingName = '验收花园1栋' AND UnitName = '1单元' AND RoomNumber = '101'
    ORDER BY HouseID LIMIT 1
);
SET @house_b = (
    SELECT HouseID FROM PropertyHouse
    WHERE BuildingName = '验收花园2栋' AND UnitName = '2单元' AND RoomNumber = '202'
    ORDER BY HouseID LIMIT 1
);

INSERT INTO HouseBindingApplication
    (ResidentID, HouseID, AreaID, BuildingName, UnitName, RoomNumber,
     HouseholdRole, ProofUrl, Status, CreatedAt)
SELECT @resident_a, @house_a, NULL, '验收花园1栋', '1单元', '101',
       'OWNER', 'phase2://resident-a-proof', 'PENDING', NOW(6)
WHERE NOT EXISTS (
    SELECT 1 FROM HouseBindingApplication WHERE ProofUrl = 'phase2://resident-a-proof'
);

INSERT INTO HouseBindingApplication
    (ResidentID, HouseID, AreaID, BuildingName, UnitName, RoomNumber,
     HouseholdRole, ProofUrl, Status, ReviewRemark, ReviewerID, CreatedAt, ReviewedAt)
SELECT @resident_b, @house_b, NULL, '验收花园2栋', '2单元', '202',
       'OWNER', 'phase2://resident-b-proof', 'APPROVED', '第二阶段验收预置审核数据',
       @admin_id, NOW(6), NOW(6)
WHERE NOT EXISTS (
    SELECT 1 FROM HouseBindingApplication WHERE ProofUrl = 'phase2://resident-b-proof'
);

INSERT INTO FamilyDelegation (GrantorID, GranteeID, Scopes, Status, ExpiresAt, CreatedAt)
SELECT @resident_b, @resident_a, 'REPAIR,POINTS,NOTIFICATION', 'ACTIVE',
       DATE_ADD(NOW(6), INTERVAL 30 DAY), NOW(6)
WHERE NOT EXISTS (
    SELECT 1 FROM FamilyDelegation
    WHERE GrantorID = @resident_b AND GranteeID = @resident_a
      AND Scopes = 'REPAIR,POINTS,NOTIFICATION' AND Status = 'ACTIVE'
);

INSERT INTO PrivacyConsent (UserID, ConsentType, Version, Granted, GrantedAt, CreatedAt)
SELECT @resident_a, 'COMMUNITY_SERVICE', '1.0', b'1', NOW(6), NOW(6)
WHERE NOT EXISTS (
    SELECT 1 FROM PrivacyConsent
    WHERE UserID = @resident_a AND ConsentType = 'COMMUNITY_SERVICE' AND Version = '1.0'
);

INSERT INTO PrivacyConsent (UserID, ConsentType, Version, Granted, GrantedAt, CreatedAt)
SELECT @resident_b, 'COMMUNITY_SERVICE', '1.0', b'1', NOW(6), NOW(6)
WHERE NOT EXISTS (
    SELECT 1 FROM PrivacyConsent
    WHERE UserID = @resident_b AND ConsentType = 'COMMUNITY_SERVICE' AND Version = '1.0'
);

INSERT INTO PointsAccount (UserID, AvailablePoints, CreatedAt, UpdatedAt, Version)
VALUES (@resident_a, 120, NOW(6), NOW(6), 0)
ON DUPLICATE KEY UPDATE AvailablePoints = 120, UpdatedAt = NOW(6);

INSERT INTO PointsAccount (UserID, AvailablePoints, CreatedAt, UpdatedAt, Version)
VALUES (@resident_b, 260, NOW(6), NOW(6), 0)
ON DUPLICATE KEY UPDATE AvailablePoints = 260, UpdatedAt = NOW(6);

INSERT INTO NotificationMessage
    (ReceiverID, MessageType, Title, Content, BizType, BizID, ReadFlag, CreatedAt)
SELECT @resident_a, 'SYSTEM', '第二阶段验收消息A', '仅居民A本人可以读取或标记已读。',
       'PHASE2_ACCEPTANCE', @resident_a, b'0', NOW(6)
WHERE NOT EXISTS (
    SELECT 1 FROM NotificationMessage
    WHERE BizType = 'PHASE2_ACCEPTANCE' AND BizID = @resident_a
);

INSERT INTO NotificationMessage
    (ReceiverID, MessageType, Title, Content, BizType, BizID, ReadFlag, CreatedAt)
SELECT @resident_b, 'SYSTEM', '第二阶段验收消息B', '居民A只能凭 NOTIFICATION 亲情授权代查。',
       'PHASE2_ACCEPTANCE', @resident_b, b'0', NOW(6)
WHERE NOT EXISTS (
    SELECT 1 FROM NotificationMessage
    WHERE BizType = 'PHASE2_ACCEPTANCE' AND BizID = @resident_b
);

SELECT @resident_a AS ResidentAID, @resident_b AS ResidentBID, @admin_id AS AdminID,
       @house_a AS HouseAID, @house_b AS HouseBID;
