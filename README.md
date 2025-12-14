# 会议预约系统

一个基于 Vue.js 前端和 Spring Boot + MyBatis 后端的会议预约系统框架。

## 技术栈

### 后端
- Spring Boot 3.2.0
- MyBatis Plus 3.5.5
- MySQL 8.0
- Java 17

### 前端
- Vue.js 3.3.4
- TypeScript 5.2.2
- Vue Router 4.2.5
- Ant Design Vue 4.0.7
- Axios 1.6.2
- Day.js 1.11.10
- pnpm 8+ (包管理器)

## 项目结构

```
meeting/
├── backend/                 # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/meeting/
│   │   │   │   ├── common/         # 通用类（Result、异常处理等）
│   │   │   │   ├── config/         # 配置类（CORS等）
│   │   │   │   ├── controller/     # 控制器层
│   │   │   │   ├── entity/         # 实体类
│   │   │   │   ├── mapper/         # MyBatis Mapper
│   │   │   │   ├── service/        # 服务层
│   │   │   │   └── MeetingApplication.java
│   │   │   └── resources/
│   │   │       ├── application.yml # 配置文件
│   │   │       └── db/
│   │   │           └── schema.sql # 数据库脚本
│   ├── Dockerfile          # 后端 Docker 镜像配置
│   ├── .dockerignore       # Docker 忽略文件
│   └── pom.xml
│
├── frontend/                # 前端项目
│   ├── src/
│   │   ├── api/            # API 接口
│   │   ├── router/         # 路由配置
│   │   ├── utils/          # 工具类
    │   │   ├── views/          # 页面组件
    │   │   ├── types/          # TypeScript 类型定义
    │   │   ├── App.vue
    │   │   └── main.ts
│   ├── public/
│   ├── Dockerfile          # 前端 Docker 镜像配置
│   ├── nginx.conf          # Nginx 配置文件
│   ├── tsconfig.json       # TypeScript 配置
│   ├── .dockerignore       # Docker 忽略文件
│   └── package.json
│
├── docker-compose.yml      # Docker Compose 配置文件
└── README.md
```

## 快速开始

### 方式一：使用 Docker 启动后端服务（推荐）

#### 环境要求
- Docker 20.10+
- Docker Compose 2.0+

#### 启动后端服务（MySQL + Spring Boot）

```bash
# 在项目根目录执行
docker-compose up -d
```

这将启动以下服务：
- **MySQL 数据库**：内部网络，不暴露端口（仅后端可访问）
- **后端服务**：`http://localhost:8080`（暴露端口供外部访问）

> **注意**：
> - MySQL 和 Backend 在同一个内部网络中，MySQL 不暴露端口，只能通过 Backend 访问
> - 前端服务不在 Docker 中，需要单独启动，请参考下面的"前端启动"部分

#### 查看服务状态

```bash
docker-compose ps
```

#### 查看日志

```bash
# 查看所有服务日志
docker-compose logs -f

# 查看特定服务日志
docker-compose logs -f backend
docker-compose logs -f mysql
```

#### 停止服务

```bash
docker-compose down
```

#### 停止并删除数据卷（清除数据库数据）

```bash
docker-compose down -v
```

**注意**：如果遇到数据库表不存在的错误，需要重新初始化数据库：

**方法一：删除数据卷重新创建（推荐）**
```bash
# 停止并删除所有数据
docker-compose down -v

# 重新启动（会自动执行 schema.sql）
docker-compose up -d
```

**方法二：手动执行 SQL 脚本**
```bash
# 如果容器正在运行，可以直接执行 SQL
docker exec -i meeting-mysql mysql -uroot -proot meeting_db < backend/src/main/resources/db/schema.sql

# 或使用提供的初始化脚本
./init-db.sh
```

#### 重新构建镜像

```bash
docker-compose build
docker-compose up -d
```

### 方式二：本地开发启动

#### 环境要求
- JDK 17+
- Maven 3.6+
- Node.js 16+
- pnpm 8+ (推荐使用 pnpm 作为包管理器)
- MySQL 8.0+
- TypeScript 5.2+

#### 后端启动

1. 创建数据库并执行初始化脚本：
```bash
mysql -u root -p < backend/src/main/resources/db/schema.sql
```

2. 修改数据库配置（`backend/src/main/resources/application.yml`）：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/meeting_db?...
    username: your_username
    password: your_password
```

3. 启动后端服务：
```bash
cd backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

#### 前端启动

**方式一：使用开发脚本（推荐）**

Linux/macOS:
```bash
cd frontend
./dev.sh
```

Windows:
```cmd
cd frontend
dev.bat
```

**方式二：手动启动**

1. 安装 pnpm（如果未安装）：
```bash
npm install -g pnpm
# 或访问 https://pnpm.io/installation
```

2. 安装依赖：
```bash
cd frontend
pnpm install
```

3. 启动开发服务器：
```bash
pnpm run dev
# 或
pnpm run serve
```

前端应用将在 `http://localhost:3000` 启动。

> **提示**：
> - 开发脚本会自动检查依赖安装、后端服务连接等，并提供友好的提示信息
> - 项目使用 pnpm 作为包管理器，请确保已安装 pnpm

## API 接口

### 会议管理

- `GET /api/meeting/list` - 获取会议列表
- `GET /api/meeting/{id}` - 获取会议详情
- `POST /api/meeting/save` - 新增会议
- `PUT /api/meeting/update` - 更新会议
- `DELETE /api/meeting/{id}` - 删除会议

## 功能特性

- ✅ 基础的会议 CRUD 操作
- ✅ 前后端分离架构
- ✅ RESTful API 设计
- ✅ 统一的响应格式
- ✅ 跨域支持
- ✅ 异常处理
- ✅ Docker 容器化部署
- ✅ Docker Compose 一键启动

## 后续开发计划

- [ ] 用户认证与授权
- [ ] 会议参与者管理
- [ ] 会议冲突检测
- [ ] 邮件/消息通知
- [ ] 会议室管理
- [ ] 会议统计报表
- [ ] 前端权限控制
- [ ] 数据分页
- [ ] 高级搜索功能

## 开发说明

本项目采用前后端分离架构，后端提供 RESTful API，前端通过 Axios 调用接口。后续功能将在此基础上逐步扩展。

