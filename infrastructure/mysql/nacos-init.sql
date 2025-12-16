-- 创建nacos数据库
CREATE DATABASE IF NOT EXISTS nacos DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE nacos;

-- 创建nacos配置表
CREATE TABLE IF NOT EXISTS config_info (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
    data_id VARCHAR(255) NOT NULL COMMENT 'data_id',
    group_id VARCHAR(255) NOT NULL COMMENT 'group_id',
    content LONGTEXT NOT NULL COMMENT 'content',
    md5 VARCHAR(32) NOT NULL COMMENT 'md5',
    gmt_create DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    gmt_modified DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    src_user TEXT COMMENT 'source user',
    src_ip VARCHAR(50) COMMENT 'source ip',
    app_name VARCHAR(128) COMMENT 'app name',
    tenant_id VARCHAR(128) DEFAULT '' COMMENT '租户字段',
    c_desc VARCHAR(256) DEFAULT NULL COMMENT 'configuration description',
    c_use VARCHAR(64) DEFAULT NULL COMMENT 'configuration usage',
    effect VARCHAR(64) DEFAULT NULL COMMENT 'configuration effect',
    type VARCHAR(64) DEFAULT NULL COMMENT 'configuration type',
    c_schema TEXT COMMENT 'configuration schema',
    encrypted_data_key TEXT NOT NULL COMMENT '秘钥',
    PRIMARY KEY (id),
    UNIQUE KEY uk_configinfo_datagrouptenant (data_id, group_id, tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='config_info';

-- 创建config_info_aggr表
CREATE TABLE IF NOT EXISTS config_info_aggr (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
    data_id VARCHAR(255) NOT NULL COMMENT 'data_id',
    group_id VARCHAR(128) NOT NULL COMMENT 'group_id',
    tenant_id VARCHAR(128) DEFAULT '' COMMENT 'tenant_id',
    datum_id VARCHAR(255) NOT NULL COMMENT 'datum_id',
    app_name VARCHAR(128) COMMENT 'app_name',
    content LONGTEXT NOT NULL COMMENT '内容',
    gmt_modified DATETIME NOT NULL COMMENT '修改时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_configinfoaggr_datagrouptenantdatum (data_id, group_id, tenant_id, datum_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='增加租户字段';

-- 创建nacos服务表
CREATE TABLE IF NOT EXISTS services (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
    name VARCHAR(128) NOT NULL COMMENT 'service name',
    group_name VARCHAR(128) NOT NULL COMMENT 'group name',
    namespace_id VARCHAR(128) NOT NULL COMMENT 'namespace id',
    protect_threshold DOUBLE NOT NULL DEFAULT 0.0 COMMENT 'protect threshold',
    metadata TEXT COMMENT 'metadata',
    selector JSON COMMENT 'selector',
    PRIMARY KEY (id),
    UNIQUE KEY uk_service_name (name, group_name, namespace_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='services';

-- 创建nacos实例表
CREATE TABLE IF NOT EXISTS instances (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
    instance_id VARCHAR(128) NOT NULL COMMENT 'instance id',
    service_id VARCHAR(128) NOT NULL COMMENT 'service id',
    ip VARCHAR(50) NOT NULL COMMENT 'ip',
    port INT(11) NOT NULL COMMENT 'port',
    weight DOUBLE NOT NULL DEFAULT 1.0 COMMENT 'weight',
    healthy TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'healthy',
    enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'enabled',
    ephemeral TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'ephemeral',
    cluster_name VARCHAR(128) NOT NULL COMMENT 'cluster name',
    metadata TEXT COMMENT 'metadata',
    PRIMARY KEY (id),
    UNIQUE KEY uk_instance_id (instance_id),
    KEY idx_service_id (service_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='instances';

-- 创建nacos用户表
CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(50) NOT NULL PRIMARY KEY,
    password VARCHAR(500) NOT NULL,
    enabled BOOLEAN NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='users';

-- 创建nacos角色表
CREATE TABLE IF NOT EXISTS roles (
    username VARCHAR(50) NOT NULL,
    role VARCHAR(50) NOT NULL,
    UNIQUE INDEX idx_user_role (username, role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='roles';

-- 插入默认用户
INSERT INTO users (username, password, enabled) VALUES ('nacos', '$2a$10$EuWPZHzz32dJN7jexM34MOeYirDdFAZm2kuWj7VEOJhhZkDrxfvUu', TRUE);
INSERT INTO roles (username, role) VALUES ('nacos', 'ROLE_ADMIN');