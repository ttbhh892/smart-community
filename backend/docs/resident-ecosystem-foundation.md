# 居民生活生态圈：第一阶段基础功能

本阶段实现两条基础能力：

1. 居民提交房屋绑定申请，物业查询并审核。
2. 现有报修工单按状态机流转，并保留状态历史。

## 初始化数据库

当前项目没有启用 Flyway 或 Liquibase。启动新接口前，请先备份数据库，再手动执行：

```text
src/main/resources/sql/resident_ecosystem_foundation.sql
```

脚本只创建 `HouseBindingApplication` 和 `RepairIssueStatusLog`，不修改已有表。

## 房屋绑定接口

### 提交申请

```http
POST /api/house-bindings
Content-Type: application/json

{
  "residentID": 2,
  "areaID": 1,
  "buildingName": "春和苑3栋",
  "unitName": "2单元",
  "roomNumber": "1201",
  "householdRole": "OWNER",
  "proofUrl": "https://example.com/proof.jpg"
}
```

`householdRole` 支持 `OWNER`、`FAMILY_MEMBER`、`TENANT`。相同居民和房屋不能重复提交待审核申请。

### 查询申请

```http
GET /api/house-bindings
GET /api/house-bindings?status=PENDING
GET /api/house-bindings?residentID=2
```

### 审核申请

```http
PATCH /api/house-bindings/1/review
Content-Type: application/json

{
  "status": "APPROVED",
  "reviewerID": 1,
  "remark": "材料核验通过"
}
```

审核结果只允许 `APPROVED` 或 `REJECTED`；驳回时必须填写原因，已审核申请不能重复处理。

## 报修状态接口

### 流转状态

```http
PATCH /api/repair-issues/1/status
Content-Type: application/json

{
  "status": "InProgress",
  "operatorID": 1,
  "remark": "维修人员已接单"
}
```

当前允许的状态流转：

```text
Pending -> InProgress -> WaitingConfirm -> Resolved
    |           |               |
 Rejected     Failed         Reopened -> InProgress
                |
             InProgress
```

状态支持驼峰、下划线或连字符输入，例如 `IN_PROGRESS` 会规范化为 `InProgress`。

### 查询状态历史

```http
GET /api/repair-issues/1/status-history
```

第一次流转旧工单时，系统会自动补记初始状态，再记录本次变更。

## 管理端入口

启动 `SmartCommunity-Admin` 后，通过菜单进入：

```text
居民生活生态圈 -> 房屋绑定审核
```

页面支持按状态筛选、创建测试申请、审核通过和填写原因后驳回。当前页面中的审核人编号为开发期占位值 `1`，接入正式管理员身份后应改为从登录态读取。

## 验证命令

后端以 Java 17 为目标版本；若本机运行 JDK 23 及以上，POM 已显式配置 Lombok 注解处理器。

```powershell
./mvnw.cmd -DskipTests package
./mvnw.cmd -DskipTests=false "-Dtest=HouseBindingApplicationServiceTest,RepairIssueWorkflowServiceTest" test
```

前端：

```powershell
pnpm install
pnpm build
```

