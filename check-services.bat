@echo off
echo 检查服务状态...

echo.
echo === Docker 服务状态 ===
docker-compose ps

echo.
echo === 检查端口占用 ===
echo 检查 MySQL (3306)...
netstat -an | findstr :3306
echo 检查 Redis (6379)...
netstat -an | findstr :6379
echo 检查 Nacos (8848)...
netstat -an | findstr :8848
echo 检查 RocketMQ NameServer (9876)...
netstat -an | findstr :9876
echo 检查 RocketMQ Broker (10909)...
netstat -an | findstr :10909
echo 检查 MinIO (9000)...
netstat -an | findstr :9000
echo 检查 Qdrant (6333)...
netstat -an | findstr :6333

echo.
echo === 服务健康检查 ===
echo 检查 Nacos...
curl -s http://localhost:8848/nacos/v1/console/health || echo "Nacos 未响应"
echo 检查 RocketMQ Console...
curl -s http://localhost:8180 || echo "RocketMQ Console 未响应"

echo.
echo 检查完成！
pause
