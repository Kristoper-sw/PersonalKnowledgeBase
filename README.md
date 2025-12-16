# AI个人知识库系统

一个基于Spring Boot + Vue 3的智能个人知识库系统，集成了多Agent协同、RAG问答、语义搜索等AI功能。

## 🚀 项目特色

- **🤖 多Agent协同**：文档解析、智能分类、向量化、RAG问答等AI Agent协同工作
- **🔄 工作流编排**：基于Temporal的分布式工作流引擎，可靠的任务编排与容错
- **🧠 智能问答**：基于RAG的智能问答系统，支持多轮对话
- **📚 知识管理**：支持多种文档格式的智能解析和分类
- **🔍 语义搜索**：基于向量数据库的语义相似性搜索
- **⚡ 实时通信**：WebSocket实时状态更新和消息推送
- **🏗️ 微服务架构**：Spring Cloud微服务，支持水平扩展

## 🛠️ 技术栈

### 后端技术
- **框架**：Spring Boot 2.7.18, Spring Cloud 2021.0.8
- **AI集成**：通义千问 (Qwen) API
- **工作流引擎**：Temporal 1.20.0
- **数据库**：MySQL 8.0, Redis 6.0, PostgreSQL 13 (Temporal)
- **消息队列**：Apache RocketMQ
- **向量数据库**：Qdrant (模拟)
- **对象存储**：MinIO
- **服务发现**：Nacos
- **API网关**：Spring Cloud Gateway

### 前端技术
- **框架**：Vue 3 + TypeScript
- **UI组件**：Element Plus
- **构建工具**：Vite
- **状态管理**：Pinia
- **路由**：Vue Router

## 📁 项目结构

```
PersonalKnowledgeBase/
├── frontend/                   # 前端项目 (Vue 3 + TypeScript)
│   ├── src/
│   │   ├── views/             # 页面组件
│   │   ├── api/               # API接口
│   │   ├── stores/            # 状态管理 (Pinia)
│   │   ├── components/        # 通用组件
│   │   ├── layout/            # 布局组件
│   │   ├── router/            # 路由配置
│   │   ├── styles/            # 样式文件
│   │   └── utils/             # 工具函数
│   ├── package.json
│   └── vite.config.ts
├── backend/                    # 后端项目 (Spring Boot)
│   ├── gateway/               # API网关 (Spring Cloud Gateway)
│   ├── common/                # 公共组件库
│   │   ├── common-core/       # 核心组件
│   │   ├── common-agent/      # Agent组件
│   │   ├── common-ai-client/  # AI客户端
│   │   ├── common-microservice/ # 微服务组件
│   │   ├── common-mybatis/    # MyBatis组件
│   │   └── common-rocketmq/  # RocketMQ组件
│   ├── services/              # 微服务
│   │   ├── user-service/      # 用户服务 (8081)
│   │   ├── knowledge-service/ # 知识服务 (8082)
│   │   ├── chat-service/      # 聊天服务 (8083)
│   │   ├── websocket-service/ # WebSocket服务 (8084)
│   │   ├── document-parser-service/    # 文档解析服务 (8087)
│   │   ├── document-analyzer-service/ # 文档分析服务 (8088)
│   │   ├── embedding-agent-service/   # 向量化服务 (8089)
│   │   └── rag-agent-service/         # RAG问答服务 (8090)
│   ├── ai-integration/        # AI集成服务
│   │   └── openai-client/     # OpenAI客户端
│   ├── temporal-workflow/     # Temporal工作流定义
│   └── infrastructure/        # 基础设施配置
│       ├── mysql/             # 数据库脚本
│       ├── rocketmq/          # 消息队列配置
│       └── temporal/          # Temporal配置
└── README.md
```

## 🚀 快速开始

### 环境要求

- Java 17+
- Node.js 16+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

### 1. 克隆项目

```bash
git clone <repository-url>
cd PersonalKnowledgeBase
```

### 2. 启动基础设施

```bash
# 启动所有基础设施服务（包括Temporal）
docker-compose up -d

# 等待所有服务启动完成（约30-60秒）
docker-compose ps
```

### 3. 初始化数据库

```bash
# 执行数据库初始化脚本
mysql -u root -p < infrastructure/mysql/init.sql
```

### 4. 启动后端服务

**重要：请按照以下顺序启动服务，确保依赖关系正确！**

#### 4.1 编译整个项目

```bash
# 进入后端目录
cd backend

# 编译所有模块
mvn clean install
```

#### 4.2 启动基础设施服务（按顺序）

**第一步：启动基础设施服务**
```bash
# 启动所有基础设施服务（MySQL、Redis、Nacos、RocketMQ、Temporal等）
docker-compose up -d

# 等待服务启动完成
docker-compose ps
```

**第二步：启动核心微服务**
```bash
# 1. 启动用户服务 (端口: 8081)
cd services/user-service
mvn spring-boot:run

# 2. 启动知识服务 (端口: 8082) - 新终端窗口
cd services/knowledge-service
mvn spring-boot:run

# 3. 启动聊天服务 (端口: 8083) - 新终端窗口
cd services/chat-service
mvn spring-boot:run

# 4. 启动WebSocket服务 (端口: 8084) - 新终端窗口
cd services/websocket-service
mvn spring-boot:run
```

**第三步：启动AI Agent服务**
```bash
# 5. 启动文档解析服务 (端口: 8087) - 新终端窗口
cd services/document-parser-service
mvn spring-boot:run

# 6. 启动文档分析服务 (端口: 8088) - 新终端窗口
cd services/document-analyzer-service
mvn spring-boot:run

# 7. 启动向量化服务 (端口: 8089) - 新终端窗口
cd services/embedding-agent-service
mvn spring-boot:run

# 8. 启动RAG问答服务 (端口: 8090) - 新终端窗口
cd services/rag-agent-service
mvn spring-boot:run
```

**第四步：启动API网关**
```bash
# 9. 启动API网关 (端口: 8080) - 新终端窗口
cd gateway
mvn spring-boot:run
```

#### 4.3 服务启动顺序总结

```
1. 基础设施服务 (Docker Compose)
   ├── MySQL (3306)
   ├── Redis (6379)
   ├── Nacos (8848)
   ├── RocketMQ (9876, 10909)
   ├── MinIO (9000)
   ├── Qdrant (6333)
   ├── PostgreSQL (5432)
   └── Temporal (7233)
   ↓
2. 核心服务: user-service → knowledge-service → chat-service → websocket-service
   ↓
3. AI Agent服务: document-parser → document-analyzer → embedding-agent → rag-agent
   ↓
4. API网关: gateway
```

#### 4.4 验证服务状态

启动完成后，可以通过以下方式验证服务状态：

```bash
# 检查服务端口是否正常监听
netstat -an | findstr :8080  # API网关
netstat -an | findstr :8081  # 用户服务
netstat -an | findstr :8082  # 知识服务
netstat -an | findstr :8083  # 聊天服务
netstat -an | findstr :8084  # WebSocket服务
netstat -an | findstr :8087  # 文档解析服务
netstat -an | findstr :8088  # 文档分析服务
netstat -an | findstr :8089  # 向量化服务
netstat -an | findstr :8090  # RAG问答服务
```

### 5. 启动前端服务

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

### 6. 访问系统

#### 6.1 主要访问地址

- **前端应用**：http://localhost:3000
- **API网关**：http://localhost:8080
- **Temporal Web UI**：http://localhost:8088

#### 6.2 服务端口分配

| 服务名称 | 端口 | 说明 |
|---------|------|------|
| **微服务** | | |
| API网关 | 8080 | 统一入口，路由到各个微服务 |
| 用户服务 | 8081 | 用户认证、用户管理 |
| 知识服务 | 8082 | 知识库管理、文档处理 |
| 聊天服务 | 8083 | 聊天对话、消息处理 |
| WebSocket服务 | 8084 | 实时通信、状态推送 |
| 文档解析服务 | 8087 | 文档内容提取 |
| 文档分析服务 | 8088 | AI智能分析、分类 |
| 向量化服务 | 8089 | 文本向量化处理 |
| RAG问答服务 | 8090 | 智能问答、检索增强 |
| **基础设施** | | |
| MySQL | 3306 | 主数据库 |
| Redis | 6379 | 缓存服务 |
| Nacos | 8848 | 服务发现与配置中心 |
| RocketMQ NameServer | 9876 | 消息队列命名服务 |
| RocketMQ Broker | 10909 | 消息队列代理 |
| RocketMQ Console | 8180 | 消息队列管理界面 |
| MinIO | 9000 | 对象存储服务 |
| Qdrant | 6333 | 向量数据库 |
| PostgreSQL | 5432 | Temporal数据库 |
| Temporal Server | 7233 | 工作流引擎 |
| Temporal Web UI | 8088 | 工作流管理界面 |

#### 6.3 健康检查

启动完成后，可以通过以下URL检查服务健康状态：

```bash
# 检查API网关
curl http://localhost:8080/actuator/health

# 检查用户服务
curl http://localhost:8081/actuator/health

# 检查知识服务
curl http://localhost:8082/actuator/health

# 检查聊天服务
curl http://localhost:8083/actuator/health
```

### 7. 快速启动脚本（可选）

为了简化启动过程，您可以创建批处理脚本来自动启动所有服务：

#### Windows 批处理脚本

创建 `start-all-services.bat`：

```batch
@echo off
echo 启动AI个人知识库系统...

echo 1. 启动Temporal Server...
cd infrastructure/temporal
docker-compose up -d
cd ../..

echo 2. 启动用户服务...
start "用户服务" cmd /k "cd services/user-service && mvn spring-boot:run"

echo 3. 启动知识服务...
start "知识服务" cmd /k "cd services/knowledge-service && mvn spring-boot:run"

echo 4. 启动聊天服务...
start "聊天服务" cmd /k "cd services/chat-service && mvn spring-boot:run"

echo 5. 启动WebSocket服务...
start "WebSocket服务" cmd /k "cd services/websocket-service && mvn spring-boot:run"

echo 6. 启动文档解析服务...
start "文档解析服务" cmd /k "cd services/document-parser-service && mvn spring-boot:run"

echo 7. 启动文档分析服务...
start "文档分析服务" cmd /k "cd services/document-analyzer-service && mvn spring-boot:run"

echo 8. 启动向量化服务...
start "向量化服务" cmd /k "cd services/embedding-agent-service && mvn spring-boot:run"

echo 9. 启动RAG问答服务...
start "RAG问答服务" cmd /k "cd services/rag-agent-service && mvn spring-boot:run"

echo 10. 启动API网关...
start "API网关" cmd /k "cd gateway && mvn spring-boot:run"

echo 所有服务启动完成！
echo 请等待30-60秒让所有服务完全启动
echo 然后访问 http://localhost:3000
pause
```

#### Linux/Mac 启动脚本

创建 `start-all-services.sh`：

```bash
#!/bin/bash
echo "启动AI个人知识库系统..."

echo "1. 启动Temporal Server..."
cd infrastructure/temporal
docker-compose up -d
cd ../..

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
```

### 8. 一键启动（推荐）

为了简化启动过程，您可以使用以下命令一键启动所有服务：

#### Windows 用户
```bash
# 使用批处理脚本一键启动
start-all-services.bat
```

#### Linux/Mac 用户
```bash
# 使用Shell脚本一键启动
chmod +x start-all-services.sh
./start-all-services.sh
```

#### 手动启动（分步骤）
```bash
# 1. 启动基础设施
docker-compose up -d

# 2. 等待30秒后启动微服务
# 然后按照文档中的顺序启动各个微服务
```

### 9. 停止服务

```bash
# 停止所有Docker服务
docker-compose down

# 停止所有微服务（手动关闭各个终端窗口）
# 或者使用 Ctrl+C 停止各个服务
```

### 10. 故障排除

#### 10.1 检查服务状态

```bash
# Windows 用户
check-services.bat

# Linux/Mac 用户
chmod +x check-services.sh
./check-services.sh
```

#### 10.2 常见问题解决

**问题1：Nacos 启动失败**
```bash
# 检查 MySQL 连接
docker logs pkb-mysql

# 检查 Nacos 日志
docker logs pkb-nacos

# 重新创建 Nacos 数据库
docker exec -it pkb-mysql mysql -u root -proot123 -e "CREATE DATABASE IF NOT EXISTS nacos;"
```

**问题2：RocketMQ Broker 启动即停止**
```bash
# 检查 NameServer 是否启动
docker logs pkb-rocketmq-nameserver

# 检查 Broker 日志
docker logs pkb-rocketmq-broker

# 重启 RocketMQ 服务
docker-compose restart rocketmq-nameserver rocketmq-broker
```

**问题3：端口冲突**
```bash
# 检查端口占用
netstat -an | findstr :8848  # Windows
netstat -an | grep :8848     # Linux/Mac

# 停止冲突的服务或修改端口配置
```

**问题4：服务启动顺序问题**
```bash
# 按正确顺序重启服务
docker-compose down
docker-compose up -d mysql redis
sleep 10
docker-compose up -d nacos
sleep 10
docker-compose up -d rocketmq-nameserver
sleep 5
docker-compose up -d rocketmq-broker
docker-compose up -d
```

#### 10.3 清理和重置

```bash
# 完全清理所有数据（谨慎使用）
docker-compose down -v
docker system prune -a

# 重新启动
docker-compose up -d
```

## 🎯 核心功能

### 1. 智能文档处理

- **多格式支持**：PDF、Word、TXT等文档格式
- **智能解析**：使用AI Agent自动提取文档内容
- **自动分类**：基于内容特征进行智能分类和标签生成
- **向量化**：将文档内容转换为向量嵌入，支持语义搜索

### 2. 智能问答系统

- **RAG问答**：基于检索增强生成的智能问答
- **多轮对话**：支持上下文相关的多轮对话
- **实时搜索**：从知识库中检索相关信息
- **答案生成**：使用AI生成准确、相关的答案

### 3. 知识管理

- **知识分类**：支持多级分类和标签管理
- **搜索功能**：关键词搜索和语义搜索
- **关联发现**：自动发现知识之间的关联关系
- **统计分析**：知识库使用统计和分析

### 4. 多Agent协同与工作流编排

- **文档解析Agent**：智能文档内容提取
- **分类Agent**：自动分类和标签生成
- **向量化Agent**：文本向量化处理
- **RAG Agent**：智能问答处理
- **Temporal工作流引擎**：
  - 编排文档处理流程（解析→分类→向量化）
  - 自动重试和容错机制
  - 工作流状态持久化和可视化
  - 分布式Worker负载均衡
  - 任务执行历史追踪

## 🔧 配置说明

### AI配置

系统使用通义千问作为AI模型，需要在配置文件中设置API密钥：

```yaml
# application.yml
ai:
  qwen:
    api-key: your-api-key
    base-url: https://dashscope.aliyuncs.com/api/v1
```

### 数据库配置

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/personal_knowledge_base
    username: root
    password: your-password
```

### Redis配置

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: your-password
```

### Temporal配置

```yaml
temporal:
  server:
    host: localhost
    port: 7233
  namespace: default
  taskqueue:
    document-processing: document-processing-task-queue
```

详细的Temporal配置和使用说明请参考：[infrastructure/temporal/README.md](infrastructure/temporal/README.md)

## 📊 系统架构

### 微服务架构

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   API Gateway   │    │   Services      │
│   (Vue 3)       │───▶│   (Gateway)     │───▶│   (Spring Boot) │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │                       │
                                ▼                       │
                       ┌─────────────────┐             │
                       │   AI Factory    │◀────────────┘
                       │   (统一AI中心)   │
                       └─────────────────┘
                                │
                                ▼
                       ┌─────────────────┐
                       │ Temporal Server │
                       │  (工作流引擎)    │
                       └─────────────────┘
```

### 工作流架构（文档处理）

```
用户上传文档 → Knowledge Service → Temporal Client
                                         ↓
                                  启动工作流
                                         ↓
                    ┌────────────────────┴────────────────────┐
                    ↓                    ↓                    ↓
              ParseActivity      ClassifyActivity      EmbeddingActivity
                    ↓                    ↓                    ↓
              文档解析Agent          分类Agent            向量化Agent
                    ↓                    ↓                    ↓
                    └────────────────────┴────────────────────┘
                                         ↓
                                  更新文档状态
                                         ↓
                                  WebSocket通知前端
```

### 数据流架构

```
用户请求 → API网关 → 微服务 → Temporal工作流 → AI Factory → 外部AI API
    ↓
WebSocket → 实时状态更新 → 前端界面
```

## 🧪 测试

### 后端测试

```bash
# 运行所有测试
mvn test

# 运行特定模块测试
mvn test -Dtest=KnowledgeServiceTest
```

### 前端测试

```bash
# 运行单元测试
npm run test

# 运行E2E测试
npm run test:e2e
```

## 📈 性能优化

- **缓存策略**：Redis缓存热点数据
- **异步处理**：多Agent异步协同处理
- **连接池**：数据库连接池优化
- **CDN加速**：静态资源CDN分发

## 🔒 安全特性

- **JWT认证**：基于JWT的用户认证
- **权限控制**：细粒度的权限管理
- **数据加密**：敏感数据加密存储
- **API限流**：防止API滥用

## 🤝 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📝 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 📞 联系方式

- 项目链接：[https://github.com/your-username/personal-knowledge-base](https://github.com/your-username/personal-knowledge-base)
- 问题反馈：[Issues](https://github.com/your-username/personal-knowledge-base/issues)

## 🙏 致谢

感谢以下开源项目的支持：

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [Element Plus](https://element-plus.org/)
- [Temporal](https://temporal.io/)
- [通义千问](https://tongyi.aliyun.com/)

---

⭐ 如果这个项目对您有帮助，请给它一个星标！