package com.pkb.ai.model;

/**
 * 流式回调接口
 */
@FunctionalInterface
public interface StreamCallback<T> {

    /**
     * 处理流式数据
     *
     * @param data 流式数据
     */
    void onData(T data);

    /**
     * 处理错误
     *
     * @param error 错误信息
     */
    default void onError(Throwable error) {
        // 默认实现：记录错误日志
        System.err.println("Stream callback error: " + error.getMessage());
    }

    /**
     * 流式结束
     */
    default void onComplete() {
        // 默认实现：空操作
    }
}
