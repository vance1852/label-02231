# 学生管理系统

基于 Vue 3 + Spring Boot 3 的学生管理系统

## How to Run

### Docker 方式（推荐）

```bash
# 启动所有服务
docker-compose up --build -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

### 本地开发

1. 启动 MySQL 数据库，执行 `backend/src/main/resources/schema.sql` 初始化数据
2. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

3. 启动前端：

```bash
cd frontend-admin
npm install
npm run dev
```

## Services

| 服务         | 地址                  | 说明                 |
| ------------ | --------------------- | -------------------- |
| 前端管理系统 | http://localhost:8081 | Vue 3 + Element Plus |
| 后端 API     | http://localhost:8080 | Spring Boot 3        |
| MySQL        | localhost:3306        | 数据库               |

## 测试账号

| 用户名 | 密码     | 角色   |
| ------ | -------- | ------ |
| admin  | admin123 | 管理员 |

## 题目内容

用 Vue 编写一个学生管理系统

---

## 功能模块

- 仪表盘：数据统计概览
- 学生管理：学生信息的增删改查
- 班级管理：班级信息的增删改查
- 用户管理：系统用户管理
- 操作日志：系统操作记录查询

## 技术栈

- 前端：Vue 3 + Vite + Element Plus + Pinia + Axios + SCSS
- 后端：Java 17 + Spring Boot 3 + MyBatis-Plus + MySQL 8.0
- 部署：Docker + Docker Compose
