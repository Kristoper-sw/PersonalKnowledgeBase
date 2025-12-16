package com.pkb.document.analyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 文档分析服务启动类
 * 分布式Agent实例 - 专门负责AI智能分析
 */
@SpringBootApplication(scanBasePackages = {"com.pkb.document.analyzer", "com.pkb.common", "com.pkb.ai"})
public class DocumentAnalyzerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DocumentAnalyzerApplication.class, args);
    }
}
