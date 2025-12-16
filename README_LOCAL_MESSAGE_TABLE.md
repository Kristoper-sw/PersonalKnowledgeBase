# 本地消息表 + RocketMQ 分布式事务方案

## 概述

本项目采用**本地消息表 + RocketMQ**的方式实现分布式事务的最终一致性，替代了原有的Temporal工作流方案。这是一种更加轻量级且易于理解的分布式事务解决方案。

## 核心设计思想

### 1. 本地消息表模式

本地消息表是保证分布式事务最终一致性的经典模式，核心思想是：

1. **业务操作和消息记录在同一个本地事务中完成**
   - 保证业务数据和消息数据的原子性
   - 利用数据库事务的ACID特性

2. **独立的消息发送机制**
   - 事务提交后，异步发送消息到MQ
   - 定时任务扫描并重试失败的消息

3. **消息幂等性保证**
   - 消费者需要实现幂等性处理
   - 通过消息ID或业务ID去重

## 技术架构

### 数据库表设计

#### local_message（本地消息表）
```sql
CREATE TABLE local_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    message_id VARCHAR(100) UNIQUE NOT NULL,      -- 消息唯一标识
    business_id VARCHAR(100) NOT NULL,            -- 业务ID
    business_type VARCHAR(50) NOT NULL,           -- 业务类型
    topic VARCHAR(100) NOT NULL,                  -- RocketMQ主题
    tag VARCHAR(100),                             -- 消息标签
    message_body LONGTEXT NOT NULL,               -- 消息内容（JSON）
    message_status TINYINT DEFAULT 0,             -- 0:待发送 1:已发送 2:失败
    send_count INT DEFAULT 0,                     -- 发送次数
    max_retry_count INT DEFAULT 3,                -- 最大重试次数
    next_retry_time TIMESTAMP,                    -- 下次重试时间
    error_message TEXT,                           -- 错误信息
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    sent_time TIMESTAMP,                          -- 发送成功时间
    deleted TINYINT DEFAULT 0,
    INDEX idx_message_status (message_status),
    INDEX idx_next_retry_time (next_retry_time)
);
```

#### document_processing_record（文档处理记录表）
```sql
CREATE TABLE document_processing_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    document_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    process_id VARCHAR(100) UNIQUE NOT NULL,      -- 处理流程ID
    current_step VARCHAR(50) NOT NULL,            -- 当前步骤
    status TINYINT DEFAULT 0,                     -- 0:处理中 1:成功 2:失败
    progress INT DEFAULT 0,                       -- 进度（0-100）
    parse_result JSON,                            -- 解析结果
    analyze_result JSON,                          -- 分析结果
    embedding_result JSON,                        -- 向量化结果
    error_message TEXT,
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP,
    INDEX idx_document_id (document_id),
    INDEX idx_process_id (process_id)
);
```

### 核心流程

#### 1. 文档处理启动流程

```java
@Transactional
public String startDocumentProcessing(...) {
    // 1. 创建处理记录
    DocumentProcessingRecord record = new DocumentProcessingRecord();
    record.setProcessId(processId);
    recordService.createRecord(record);
    
    // 2. 创建本地消息
    LocalMessage localMessage = new LocalMessage();
    localMessage.setMessageId(UUID.randomUUID().toString());
    localMessage.setTopic("document-parse");
    localMessage.setMessageBody(messageJson);
    localMessageService.createMessage(localMessage);
    
    // 3. 事务提交后，异步发送消息
    localMessageService.sendMessage(localMessage.getMessageId());
    
    return processId;
}
```

#### 2. 消息处理链路

```
1. 文档解析 (document-parse)
   ↓
2. 文档分析 (document-analyze)
   ↓
3. 文档向量化 (document-embedding)
   ↓
4. 完成
```

每个步骤都会：
- 处理上一步的结果
- 更新处理记录
- 在本地事务中保存下一步的消息
- 异步发送消息到MQ

#### 3. 消息重试机制

定时任务每分钟扫描一次：

```java
@Scheduled(cron = "0 * * * * ?")
public void retryFailedMessages() {
    // 1. 查询需要重试的消息
    List<LocalMessage> messages = localMessageService.getRetryMessages(100);
    
    // 2. 重新发送
    for (LocalMessage message : messages) {
        localMessageService.sendMessage(message.getMessageId());
    }
    
    // 3. 记录超过最大重试次数的消息（需人工介入）
    List<LocalMessage> failedMessages = 
        localMessageService.getMaxRetryFailedMessages(10);
}
```

重试策略采用**指数退避**：
- 第1次失败：1分钟后重试
- 第2次失败：2分钟后重试
- 第3次失败：4分钟后重试
- 超过最大次数：人工介入

## 相比Temporal的优势

### 1. 技术栈简化
- **Temporal**: 需要额外部署Temporal Server、PostgreSQL、Web UI
- **本地消息表**: 只需要已有的MySQL + RocketMQ

### 2. 学习成本更低
- **Temporal**: 需要学习Workflow、Activity等概念
- **本地消息表**: 基于数据库事务，更容易理解

### 3. 更能展示技术深度
面试时能够说明：
- 分布式事务的CAP理论和BASE理论
- 最终一致性的实现原理
- 本地消息表的设计思想
- 消息幂等性的保证
- 消息重试和补偿机制

### 4. 灵活性更高
- 可以自定义重试策略
- 可以根据业务需要调整消息处理逻辑
- 更容易集成到现有系统

## 核心类说明

### 实体类
- `LocalMessage`: 本地消息实体
- `DocumentProcessingRecord`: 文档处理记录实体

### Mapper
- `LocalMessageMapper`: 本地消息Mapper（包含重试查询）
- `DocumentProcessingRecordMapper`: 文档处理记录Mapper

### 服务类
- `LocalMessageService`: 本地消息服务（创建、发送、重试）
- `DocumentProcessingRecordService`: 文档处理记录服务
- `DocumentProcessingService`: 文档处理编排服务

### 消费者
- `DocumentParseConsumer`: 文档解析消费者
- `DocumentAnalyzeConsumer`: 文档分析消费者
- `DocumentEmbeddingConsumer`: 文档向量化消费者

### 定时任务
- `LocalMessageRetryTask`: 消息重试定时任务

## RocketMQ Topic设计

```java
public class TopicConstant {
    // 文档处理相关Topic
    public static final String DOCUMENT_PARSE = "document-parse";
    public static final String DOCUMENT_ANALYZE = "document-analyze";
    public static final String DOCUMENT_EMBEDDING = "document-embedding";
    public static final String DOCUMENT_STATUS = "document-status";
}
```

## 最佳实践

### 1. 消息幂等性
消费者必须实现幂等性处理：
```java
@Override
public void onMessage(String message) {
    DocumentProcessMessage msg = parse(message);
    
    // 检查是否已处理
    if (isProcessed(msg.getProcessId())) {
        log.info("消息已处理，跳过: {}", msg.getProcessId());
        return;
    }
    
    // 处理业务逻辑
    processDocument(msg);
}
```

### 2. 事务边界控制
```java
@Transactional
public void handleParseResult(...) {
    // 1. 更新处理记录
    recordService.saveParseResult(...);
    
    // 2. 创建下一步消息（在同一事务中）
    LocalMessage message = new LocalMessage();
    localMessageService.createMessage(message);
    
    // 事务提交
}

// 3. 事务外发送消息
localMessageService.sendMessage(messageId);
```

### 3. 异常处理
```java
try {
    // 业务处理
    processDocument(message);
} catch (Exception e) {
    log.error("处理失败", e);
    // 标记处理失败
    documentProcessingService.handleProcessingFailed(
        processId, step, e.getMessage()
    );
    // 抛出异常，触发RocketMQ重试
    throw new RuntimeException("处理失败", e);
}
```

## 配置说明

### application.yml
```yaml
# RocketMQ配置
rocketmq:
  name-server: localhost:9876
  producer:
    group: knowledge-producer-group
    send-message-timeout: 3000
    retry-times-when-send-failed: 2
  consumer:
    group: knowledge-consumer-group

# 本地消息表配置
local-message:
  retry:
    max-count: 3      # 最大重试次数
    interval: 60      # 重试间隔（秒）
```

## 监控和运维

### 1. 监控指标
- 待发送消息数量
- 发送失败消息数量
- 超过最大重试次数的消息数量
- 消息处理平均耗时

### 2. 告警规则
- 待发送消息积压超过100条
- 发送失败率超过5%
- 超过最大重试次数的消息出现

### 3. 数据清理
定期清理已发送成功且超过一定时间的消息记录：
```sql
DELETE FROM local_message 
WHERE message_status = 1 
AND sent_time < DATE_SUB(NOW(), INTERVAL 7 DAY);
```

## 总结

本地消息表 + RocketMQ方案是一种**成熟、可靠、易于理解**的分布式事务解决方案。它通过数据库事务保证本地操作和消息记录的原子性，通过消息队列实现异步解耦，通过定时重试保证最终一致性。

这个方案特别适合面试展示，因为它：
1. 体现了对分布式事务的深刻理解
2. 展示了工程实践能力
3. 能够清晰地阐述技术选型和权衡
4. 代码实现清晰，易于Review

## 参考资料

- [分布式事务解决方案](https://www.cnblogs.com/savorboard/p/distributed-transaction-solutions.html)
- [本地消息表模式](https://microservices.io/patterns/data/transactional-outbox.html)
- [RocketMQ最佳实践](https://rocketmq.apache.org/docs/bestPractice/01bestpractice/)

