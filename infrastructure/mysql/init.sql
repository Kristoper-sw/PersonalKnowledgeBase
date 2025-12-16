-- 创建数据库
CREATE DATABASE IF NOT EXISTS personal_knowledge_base DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE personal_knowledge_base;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    email VARCHAR(100) UNIQUE NOT NULL COMMENT '邮箱',
    password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(500) COMMENT '头像URL',
    phone VARCHAR(20) COMMENT '手机号',
    bio TEXT COMMENT '个人简介',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 知识分类表
CREATE TABLE IF NOT EXISTS knowledge_categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(100) NOT NULL COMMENT '分类名称',
    parent_id BIGINT COMMENT '父分类ID',
    description TEXT COMMENT '分类描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (parent_id) REFERENCES knowledge_categories(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识分类表';

-- 知识库表
CREATE TABLE IF NOT EXISTS knowledge_base (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '知识ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    category_id BIGINT COMMENT '分类ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content LONGTEXT COMMENT '内容',
    summary TEXT COMMENT '摘要',
    tags JSON COMMENT '标签',
    file_path VARCHAR(500) COMMENT '文件路径',
    file_name VARCHAR(255) COMMENT '文件名',
    file_type VARCHAR(50) COMMENT '文件类型',
    file_size BIGINT COMMENT '文件大小',
    mime_type VARCHAR(100) COMMENT 'MIME类型',
    source_url VARCHAR(500) COMMENT '来源URL',
    author VARCHAR(100) COMMENT '作者',
    publish_date DATE COMMENT '发布日期',
    language VARCHAR(10) DEFAULT 'zh-CN' COMMENT '语言',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-草稿，-1-已删除',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞次数',
    share_count INT DEFAULT 0 COMMENT '分享次数',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES knowledge_categories(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_category_id (category_id),
    INDEX idx_title (title),
    INDEX idx_create_time (create_time),
    INDEX idx_status (status),
    FULLTEXT idx_content (title, content, summary)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库表';

-- Agent信息表
CREATE TABLE IF NOT EXISTS agents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Agent ID',
    agent_id VARCHAR(100) UNIQUE NOT NULL COMMENT 'Agent唯一标识',
    name VARCHAR(100) NOT NULL COMMENT 'Agent名称',
    type VARCHAR(50) NOT NULL COMMENT 'Agent类型',
    status VARCHAR(20) DEFAULT 'offline' COMMENT '状态：online-在线，offline-离线，busy-忙碌，idle-空闲',
    description TEXT COMMENT '描述',
    capabilities JSON COMMENT '能力配置',
    config JSON COMMENT '配置参数',
    metrics JSON COMMENT '性能指标',
    register_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    last_heartbeat TIMESTAMP COMMENT '最后心跳时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_agent_id (agent_id),
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_register_time (register_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Agent信息表';

-- 任务表
CREATE TABLE IF NOT EXISTS tasks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    task_id VARCHAR(100) UNIQUE NOT NULL COMMENT '任务唯一标识',
    agent_id VARCHAR(100) COMMENT '执行Agent ID',
    task_type VARCHAR(50) NOT NULL COMMENT '任务类型',
    priority TINYINT DEFAULT 2 COMMENT '优先级：1-低，2-普通，3-高，4-紧急，5-最高',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待分配，assigned-已分配，running-执行中，success-成功，failed-失败，cancelled-已取消',
    input_data JSON COMMENT '输入数据',
    output_data JSON COMMENT '输出数据',
    parameters JSON COMMENT '任务参数',
    error_message TEXT COMMENT '错误信息',
    timeout BIGINT DEFAULT 300000 COMMENT '超时时间（毫秒）',
    retry_count INT DEFAULT 0 COMMENT '重试次数',
    max_retry_count INT DEFAULT 3 COMMENT '最大重试次数',
    start_time TIMESTAMP COMMENT '开始时间',
    end_time TIMESTAMP COMMENT '结束时间',
    execution_time BIGINT COMMENT '执行时间（毫秒）',
    creator VARCHAR(50) COMMENT '创建者',
    callback_url VARCHAR(500) COMMENT '回调URL',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    FOREIGN KEY (agent_id) REFERENCES agents(agent_id) ON DELETE SET NULL,
    INDEX idx_task_id (task_id),
    INDEX idx_agent_id (agent_id),
    INDEX idx_task_type (task_type),
    INDEX idx_status (status),
    INDEX idx_priority (priority),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务表';

-- 对话会话表
CREATE TABLE IF NOT EXISTS chat_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会话ID',
    session_id VARCHAR(100) UNIQUE NOT NULL COMMENT '会话唯一标识',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(200) COMMENT '会话标题',
    model VARCHAR(50) COMMENT '使用的AI模型',
    settings JSON COMMENT '会话设置',
    message_count INT DEFAULT 0 COMMENT '消息数量',
    last_message_time TIMESTAMP COMMENT '最后消息时间',
    status TINYINT DEFAULT 1 COMMENT '状态：1-活跃，0-已结束',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_session_id (session_id),
    INDEX idx_user_id (user_id),
    INDEX idx_last_message_time (last_message_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='对话会话表';

-- 对话消息表
CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    session_id VARCHAR(100) NOT NULL COMMENT '会话ID',
    message_id VARCHAR(100) UNIQUE NOT NULL COMMENT '消息唯一标识',
    role VARCHAR(20) NOT NULL COMMENT '角色：user-用户，assistant-助手，system-系统',
    content LONGTEXT NOT NULL COMMENT '消息内容',
    sources JSON COMMENT '参考来源',
    tokens INT COMMENT '令牌数量',
    cost DECIMAL(10, 4) COMMENT '成本',
    response_time BIGINT COMMENT '响应时间（毫秒）',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    FOREIGN KEY (session_id) REFERENCES chat_sessions(session_id) ON DELETE CASCADE,
    INDEX idx_session_id (session_id),
    INDEX idx_message_id (message_id),
    INDEX idx_role (role),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='对话消息表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key VARCHAR(100) UNIQUE NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_type VARCHAR(20) DEFAULT 'string' COMMENT '配置类型：string-字符串，number-数字，boolean-布尔，json-JSON',
    description VARCHAR(500) COMMENT '配置描述',
    is_public TINYINT DEFAULT 0 COMMENT '是否公开：0-私有，1-公开',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    create_by VARCHAR(50) COMMENT '创建人',
    update_by VARCHAR(50) COMMENT '更新人',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_config_key (config_key),
    INDEX idx_is_public (is_public)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    operation VARCHAR(100) NOT NULL COMMENT '操作类型',
    module VARCHAR(50) COMMENT '模块',
    description VARCHAR(500) COMMENT '操作描述',
    request_method VARCHAR(10) COMMENT '请求方法',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_data TEXT COMMENT '响应数据',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理',
    execution_time BIGINT COMMENT '执行时间（毫秒）',
    status TINYINT DEFAULT 1 COMMENT '状态：1-成功，0-失败',
    error_message TEXT COMMENT '错误信息',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_operation (operation),
    INDEX idx_module (module),
    INDEX idx_create_time (create_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 插入初始数据
INSERT INTO users (username, email, password_hash, nickname, role) VALUES
('admin', 'admin@pkb.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKyVqVJxK8K8K8K8K8K8K8K8K8K', '管理员', 'ADMIN'),
('demo', 'demo@pkb.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKyVqVJxK8K8K8K8K8K8K8K8K8K', '演示用户', 'USER');

INSERT INTO knowledge_categories (user_id, name, description) VALUES
(1, '技术文档', '技术相关的文档和资料'),
(1, '学习笔记', '学习过程中的笔记和总结'),
(1, '项目资料', '项目相关的文档和资料'),
(2, '技术文档', '技术相关的文档和资料'),
(2, '学习笔记', '学习过程中的笔记和总结');

-- 本地消息表（用于分布式事务一致性保证）
CREATE TABLE IF NOT EXISTS local_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    message_id VARCHAR(100) UNIQUE NOT NULL COMMENT '消息唯一标识',
    business_id VARCHAR(100) NOT NULL COMMENT '业务ID（如文档ID）',
    business_type VARCHAR(50) NOT NULL COMMENT '业务类型',
    topic VARCHAR(100) NOT NULL COMMENT 'RocketMQ主题',
    tag VARCHAR(100) COMMENT '消息标签',
    message_body LONGTEXT NOT NULL COMMENT '消息内容（JSON格式）',
    message_status TINYINT DEFAULT 0 COMMENT '消息状态：0-待发送，1-已发送，2-发送失败',
    send_count INT DEFAULT 0 COMMENT '发送次数',
    max_retry_count INT DEFAULT 3 COMMENT '最大重试次数',
    next_retry_time TIMESTAMP COMMENT '下次重试时间',
    error_message TEXT COMMENT '错误信息',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    sent_time TIMESTAMP COMMENT '发送成功时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_message_id (message_id),
    INDEX idx_business_id (business_id),
    INDEX idx_business_type (business_type),
    INDEX idx_message_status (message_status),
    INDEX idx_next_retry_time (next_retry_time),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='本地消息表-分布式事务';

-- 文档处理记录表（记录文档处理的各个步骤）
CREATE TABLE IF NOT EXISTS document_processing_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    document_id BIGINT NOT NULL COMMENT '文档ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    process_id VARCHAR(100) UNIQUE NOT NULL COMMENT '处理流程ID',
    current_step VARCHAR(50) NOT NULL COMMENT '当前步骤：PARSING-解析中，ANALYZING-分析中，EMBEDDING-向量化中，COMPLETED-完成，FAILED-失败',
    status TINYINT DEFAULT 0 COMMENT '状态：0-处理中，1-成功，2-失败',
    progress INT DEFAULT 0 COMMENT '进度（0-100）',
    parse_result JSON COMMENT '解析结果',
    analyze_result JSON COMMENT '分析结果',
    embedding_result JSON COMMENT '向量化结果',
    error_message TEXT COMMENT '错误信息',
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
    end_time TIMESTAMP COMMENT '结束时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    FOREIGN KEY (document_id) REFERENCES knowledge_base(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_document_id (document_id),
    INDEX idx_user_id (user_id),
    INDEX idx_process_id (process_id),
    INDEX idx_current_step (current_step),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文档处理记录表';

INSERT INTO system_config (config_key, config_value, config_type, description, is_public) VALUES
('system.name', 'AI个人知识库系统', 'string', '系统名称', 1),
('system.version', '1.0.0', 'string', '系统版本', 1),
('ai.default_model', 'gpt-4', 'string', '默认AI模型', 0),
('ai.max_tokens', '2000', 'number', 'AI最大令牌数', 0),
('ai.temperature', '0.7', 'number', 'AI温度参数', 0),
('sync.auto_sync', 'true', 'boolean', '自动同步开关', 0),
('sync.sync_interval', '15', 'number', '同步间隔（分钟）', 0);
