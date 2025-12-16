package com.pkb.common.core.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 返回结果状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAILED(500, "操作失败"),
    VALIDATE_FAILED(400, "参数检验失败"),
    UNAUTHORIZED(401, "暂未登录或token已经过期"),
    FORBIDDEN(403, "没有相关权限"),

    // 用户相关
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    USER_PASSWORD_ERROR(1003, "密码错误"),
    USER_ACCOUNT_DISABLED(1004, "账户已被禁用"),

    // 知识库相关
    KNOWLEDGE_NOT_FOUND(2001, "知识不存在"),
    KNOWLEDGE_CATEGORY_NOT_FOUND(2002, "知识分类不存在"),
    KNOWLEDGE_UPLOAD_FAILED(2003, "知识上传失败"),
    KNOWLEDGE_PROCESSING_FAILED(2004, "知识处理失败"),

    // Agent相关
    AGENT_NOT_FOUND(3001, "Agent不存在"),
    AGENT_OFFLINE(3002, "Agent离线"),
    AGENT_TASK_FAILED(3003, "Agent任务执行失败"),
    AGENT_COORDINATION_FAILED(3004, "Agent协调失败"),

    // AI相关
    AI_SERVICE_UNAVAILABLE(4001, "AI服务不可用"),
    AI_API_CALL_FAILED(4002, "AI API调用失败"),
    AI_MODEL_NOT_FOUND(4003, "AI模型不存在"),
    AI_QUOTA_EXCEEDED(4004, "AI配额已超限"),

    // 搜索相关
    SEARCH_INDEX_NOT_FOUND(5001, "搜索索引不存在"),
    SEARCH_QUERY_FAILED(5002, "搜索查询失败"),
    VECTOR_SEARCH_FAILED(5003, "向量搜索失败"),

    // 系统相关
    SYSTEM_ERROR(9001, "系统内部错误"),
    DATABASE_ERROR(9002, "数据库操作失败"),
    NETWORK_ERROR(9003, "网络连接失败"),
    FILE_OPERATION_FAILED(9004, "文件操作失败");

    private final Integer code;
    private final String message;
}
