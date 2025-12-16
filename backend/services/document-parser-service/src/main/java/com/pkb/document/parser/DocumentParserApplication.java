package com.pkb.document.parser;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 文档解析服务启动类
 * 分布式Agent实例 - 专门负责文档内容提取
 */
@SpringBootApplication(scanBasePackages = {"com.pkb.document.parser", "com.pkb.common"})
public class DocumentParserApplication {

    public static void main(String[] args) {
        SpringApplication.run(DocumentParserApplication.class, args);
    }
}
