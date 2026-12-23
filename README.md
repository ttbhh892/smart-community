# Smart Community · 智慧社区服务与决策协同系统

一个面向社区居民、物业人员和管理员的全栈智慧社区项目，覆盖房屋绑定、家庭档案、报修工单、积分权益、邻里互助、通知审计与 AI Agent 客服等业务。

## 项目结构

```text
smart-community/
├── backend/    Spring Boot 后端
└── frontend/   Vue 3 管理端与居民端
```

## 核心功能

- 居民、工作人员和管理员登录及权限隔离
- 房屋绑定申请、审核与家庭档案管理
- 报修工单创建、状态流转、处理记录与居民确认
- 积分账户、积分明细、权益商品与幂等兑换
- 邻里互助任务发布、接单和状态管理
- 社区通知、隐私授权及操作审计
- 智慧社区 Agent 客服
  - OpenRouter 大模型接入
  - 多轮会话上下文
  - 社区知识检索
  - 居民积分、报修、房屋和通知等只读工具
  - 模型故障降级与执行日志
  - 无关问题领域拦截，避免不必要的模型调用

## 技术栈

### 后端

- Java 17、Spring Boot 3.3
- Spring Data JPA、MySQL 8、Flyway
- Sa-Token、BCrypt
- Maven、JUnit 5、Mockito
- Docker Compose

### 前端

- Vue 3、TypeScript、Vite
- Pinia、Vue Router、Axios
- Ant Design Vue、Element Plus、ECharts

### AI Agent

- OpenRouter OpenAI-compatible API
- Prompt orchestration、RAG、多轮上下文
- 受控业务工具、风险确认、规则降级和调用审计

## 本地运行

### 1. 启动数据库和后端

```powershell
cd backend
docker compose up -d mysql
.\mvnw.cmd clean package -DskipTests

$env:AGENT_API_KEY="your-openrouter-api-key"
$env:AGENT_MODEL_NAME="nvidia/nemotron-3.5-lightning:free"

java -jar .\target\SmartCommunity-0.0.1-SNAPSHOT.jar
```

后端默认运行在 `http://localhost:8080`，Swagger UI 位于：

```text
http://localhost:8080/swagger-ui.html
```

### 2. 启动前端

```powershell
cd frontend
pnpm install
pnpm dev
```

## 测试

```powershell
cd backend
.\mvnw.cmd -DskipTests=false test
```

## 配置与安全

所有真实凭据都必须通过环境变量提供，禁止提交到 Git：

- `AGENT_API_KEY`：OpenRouter API Key
- `ZHIPU_API_KEY`：可选的智谱 GLM Key
- `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`：数据库配置
- `ALIBABA_CLOUD_ACCESS_KEY_ID`、`ALIBABA_CLOUD_ACCESS_KEY_SECRET`：可选 OSS 凭据

仓库不包含真实 API Key、SSH 私钥、数据库数据或生产环境凭据。

## 数据库迁移

数据库版本由 `backend/src/main/resources/db/migration` 下的 Flyway 脚本维护。生产环境建议设置：

```powershell
$env:JPA_DDL_AUTO="validate"
```

## 说明

本项目用于软件工程实践和个人技术作品展示。生产部署前仍需根据实际环境完善 HTTPS、密钥托管、监控告警、备份恢复和容量评估。

