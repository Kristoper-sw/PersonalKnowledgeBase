package com.pkb.embedding;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 向量化服务启动类
 * 分布式Agent实例 - 专门负责向量化处理
 */
@SpringBootApplication(scanBasePackages = {"com.pkb.embedding", "com.pkb.common", "com.pkb.ai"})
public class EmbeddingAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmbeddingAgentApplication.class, args);
    }
}
