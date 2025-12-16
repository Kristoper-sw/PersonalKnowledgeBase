package com.pkb.rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * RAG问答服务启动类
 * 分布式Agent实例 - 专门负责RAG问答处理
 */
@SpringBootApplication(scanBasePackages = {"com.pkb.rag", "com.pkb.common", "com.pkb.ai"})
public class RAGAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(RAGAgentApplication.class, args);
    }
}
