#!/bin/bash
echo "检查服务状态..."

echo
echo "=== Docker 服务状态 ==="
docker-compose ps

echo
echo "=== 检查端口占用 ==="
echo "检查 MySQL (3306)..."
netstat -an | grep :3306 || echo "端口 3306 未监听"
echo "检查 Redis (6379)..."
netstat -an | grep :6379 || echo "端口 6379 未监听"
echo "检查 Nacos (8848)..."
netstat -an | grep :8848 || echo "端口 8848 未监听"
echo "检查 RocketMQ NameServer (9876)..."
netstat -an | grep :9876 || echo "端口 9876 未监听"
echo "检查 RocketMQ Broker (10909)..."
netstat -an | grep :10909 || echo "端口 10909 未监听"
echo "检查 MinIO (9000)..."
netstat -an | grep :9000 || echo "端口 9000 未监听"
echo "检查 Qdrant (6333)..."
netstat -an | grep :6333 || echo "端口 6333 未监听"

echo
echo "=== 服务健康检查 ==="
echo "检查 Nacos..."
curl -s http://localhost:8848/nacos/v1/console/health || echo "Nacos 未响应"
echo "检查 RocketMQ Console..."
curl -s http://localhost:8180 || echo "RocketMQ Console 未响应"

echo
echo "检查完成！"
