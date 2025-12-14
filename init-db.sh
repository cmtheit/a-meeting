#!/bin/bash

# 数据库初始化脚本
# 用于在数据库已存在的情况下手动执行 schema.sql

echo "正在初始化数据库..."

# 检查容器是否运行
if ! docker ps | grep -q meeting-mysql; then
    echo "错误: MySQL 容器未运行，请先启动容器"
    exit 1
fi

# 执行 SQL 脚本
docker exec -i meeting-mysql mysql -uroot -proot < backend/src/main/resources/db/schema.sql

if [ $? -eq 0 ]; then
    echo "数据库初始化成功！"
else
    echo "数据库初始化失败！"
    exit 1
fi

