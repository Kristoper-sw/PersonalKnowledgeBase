package com.pkb.knowledge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 知识管理服务启动类
 */
@SpringBootApplication(scanBasePackages = {"com.pkb.knowledge", "com.pkb.common"})
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling  // 启用定时任务支持
public class KnowledgeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(KnowledgeServiceApplication.class, args);
    }
}
