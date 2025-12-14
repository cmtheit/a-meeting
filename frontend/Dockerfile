# 构建阶段
FROM node:18-alpine AS build
WORKDIR /app

# 复制 package 文件并安装依赖
COPY package*.json ./
RUN npm install

# 复制源代码并构建
COPY . .
RUN npm run build

# 运行阶段 - 使用 nginx 提供静态文件服务
FROM nginx:alpine
WORKDIR /usr/share/nginx/html

# 删除默认的 nginx 配置
RUN rm -rf ./*

# 从构建阶段复制构建产物
COPY --from=build /app/dist .

# 复制 nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]

