# 会议预约系统部署说明

## 部署服务器信息
- 服务器地址: http://staging.hilfs.cn
- 前端 API 地址: http://staging.hilfs.cn/api

## 打包文件位置

### 前端打包文件
- 位置: `frontend/dist/`
- 内容: 静态文件（HTML、CSS、JS）

### 后端打包文件
- 位置: `backend/target/meeting-backend-1.0.0.jar`
- 内容: Spring Boot 可执行 JAR 文件

## 部署步骤

### 方式一：使用 Docker Compose（推荐）

#### 1. 准备文件
将以下文件上传到服务器：
- `docker-compose.yml`
- `backend/target/meeting-backend-1.0.0.jar`
- `backend/Dockerfile`
- `backend/src/main/resources/db/schema.sql`
- `frontend/dist/` 目录（整个目录）

#### 2. 修改 docker-compose.yml
确保后端服务暴露的端口正确（默认 8080），如果需要修改端口，请更新 `docker-compose.yml` 中的端口映射。

#### 3. 启动服务
```bash
# 停止旧服务（如果有）
docker-compose down

# 构建并启动服务
docker-compose up -d --build

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f backend
```

#### 4. 配置 Nginx（前端静态文件服务）
创建 Nginx 配置文件 `/etc/nginx/sites-available/meeting`：

```nginx
server {
    listen 80;
    server_name staging.hilfs.cn;

    # 前端静态文件
    location / {
        root /path/to/frontend/dist;
        try_files $uri $uri/ /index.html;
        index index.html;
    }

    # 后端 API 代理
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

启用配置：
```bash
sudo ln -s /etc/nginx/sites-available/meeting /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

### 方式二：手动部署（不使用 Docker）

#### 1. 部署后端

##### 1.1 安装 Java 17
```bash
sudo apt update
sudo apt install openjdk-17-jdk -y
java -version
```

##### 1.2 安装 MySQL 8.0
```bash
sudo apt install mysql-server -y
sudo mysql_secure_installation
```

##### 1.3 创建数据库
```bash
mysql -u root -p
```

执行 SQL：
```sql
CREATE DATABASE meeting_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

导入数据库结构：
```bash
mysql -u root -p meeting_db < backend/src/main/resources/db/schema.sql
```

##### 1.4 配置后端
编辑 `backend/src/main/resources/application.yml`，确保数据库连接信息正确：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/meeting_db?useUnicode=true&characterEncoding=UTF-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

重新打包：
```bash
cd backend
mvn clean package -DskipTests
```

##### 1.5 运行后端
```bash
# 创建应用目录
sudo mkdir -p /opt/meeting/backend
sudo cp backend/target/meeting-backend-1.0.0.jar /opt/meeting/backend/

# 创建 systemd 服务
sudo nano /etc/systemd/system/meeting-backend.service
```

服务文件内容：
```ini
[Unit]
Description=Meeting Backend Service
After=network.target mysql.service

[Service]
Type=simple
User=www-data
WorkingDirectory=/opt/meeting/backend
ExecStart=/usr/bin/java -jar /opt/meeting/backend/meeting-backend-1.0.0.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

启动服务：
```bash
sudo systemctl daemon-reload
sudo systemctl enable meeting-backend
sudo systemctl start meeting-backend
sudo systemctl status meeting-backend
```

#### 2. 部署前端

##### 2.1 安装 Nginx
```bash
sudo apt install nginx -y
```

##### 2.2 部署静态文件
```bash
sudo mkdir -p /var/www/meeting
sudo cp -r frontend/dist/* /var/www/meeting/
sudo chown -R www-data:www-data /var/www/meeting
```

##### 2.3 配置 Nginx
创建配置文件 `/etc/nginx/sites-available/meeting`（内容同方式一）

启用配置：
```bash
sudo ln -s /etc/nginx/sites-available/meeting /etc/nginx/sites-enabled/
sudo rm /etc/nginx/sites-enabled/default  # 可选：删除默认配置
sudo nginx -t
sudo systemctl reload nginx
```

## 验证部署

### 1. 检查后端服务
```bash
# 检查服务状态
curl http://localhost:8080/api/room/list

# 或使用浏览器访问
http://staging.hilfs.cn/api/room/list
```

### 2. 检查前端
访问 http://staging.hilfs.cn，应该能看到登录页面。

### 3. 测试功能
- 使用默认管理员账号登录：用户名 `admin`，密码 `admin123`
- 测试用户注册
- 测试会议预约功能

## 常见问题

### 1. 后端无法连接数据库
- 检查 MySQL 服务是否运行：`sudo systemctl status mysql`
- 检查数据库连接配置是否正确
- 检查防火墙设置

### 2. 前端无法访问后端 API
- 检查 Nginx 配置中的 proxy_pass 地址是否正确
- 检查后端服务是否正常运行
- 检查 CORS 配置（后端已配置允许跨域）

### 3. 静态资源 404
- 检查 Nginx 配置中的 root 路径是否正确
- 检查文件权限：`sudo chown -R www-data:www-data /var/www/meeting`

### 4. 端口被占用
- 检查端口占用：`sudo netstat -tlnp | grep 8080`
- 修改 docker-compose.yml 或 application.yml 中的端口配置

## 更新部署

### 更新前端
```bash
# 重新打包前端
cd frontend
pnpm run build

# 上传新的 dist 目录到服务器
# 替换 /var/www/meeting 或 Docker 中的静态文件目录
```

### 更新后端
```bash
# 重新打包后端
cd backend
mvn clean package -DskipTests

# 如果使用 Docker
docker-compose restart backend

# 如果使用 systemd
sudo systemctl restart meeting-backend
```

## 日志查看

### Docker 方式
```bash
# 查看后端日志
docker-compose logs -f backend

# 查看 MySQL 日志
docker-compose logs -f mysql
```

### 手动部署方式
```bash
# 查看后端日志
sudo journalctl -u meeting-backend -f

# 查看 Nginx 日志
sudo tail -f /var/log/nginx/access.log
sudo tail -f /var/log/nginx/error.log
```

## 安全建议

1. **使用 HTTPS**：配置 SSL 证书，启用 HTTPS
2. **数据库安全**：使用强密码，限制数据库访问权限
3. **防火墙**：只开放必要的端口（80, 443）
4. **定期备份**：定期备份数据库和配置文件

## 联系信息

如有问题，请联系开发团队。

