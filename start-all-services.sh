#!/bin/bash
echo "启动AI个人知识库系统..."

echo "1. 启动基础设施服务..."
docker-compose up -d
echo "等待基础设施服务启动完成..."
sleep 30

echo "2. 启动用户服务..."
gnome-terminal -- bash -c "cd services/user-service && mvn spring-boot:run; exec bash"

echo "3. 启动知识服务..."
gnome-terminal -- bash -c "cd services/knowledge-service && mvn spring-boot:run; exec bash"

echo "4. 启动聊天服务..."
gnome-terminal -- bash -c "cd services/chat-service && mvn spring-boot:run; exec bash"

echo "5. 启动WebSocket服务..."
gnome-terminal -- bash -c "cd services/websocket-service && mvn spring-boot:run; exec bash"

echo "6. 启动文档解析服务..."
gnome-terminal -- bash -c "cd services/document-parser-service && mvn spring-boot:run; exec bash"

echo "7. 启动文档分析服务..."
gnome-terminal -- bash -c "cd services/document-analyzer-service && mvn spring-boot:run; exec bash"

echo "8. 启动向量化服务..."
gnome-terminal -- bash -c "cd services/embedding-agent-service && mvn spring-boot:run; exec bash"

echo "9. 启动RAG问答服务..."
gnome-terminal -- bash -c "cd services/rag-agent-service && mvn spring-boot:run; exec bash"

echo "10. 启动API网关..."
gnome-terminal -- bash -c "cd gateway && mvn spring-boot:run; exec bash"

echo "所有服务启动完成！"
echo "请等待30-60秒让所有服务完全启动"
echo "然后访问 http://localhost:3000"
