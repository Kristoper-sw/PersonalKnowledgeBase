package com.pkb.common.rocketmq.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * RocketMQ配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "rocketmq")
public class RocketMQConfig {

    /**
     * NameServer地址
     */
    private String nameServer = "localhost:9876";

    /**
     * 生产者组名
     */
    private String producerGroup = "pkb-producer-group";

    /**
     * 消费者组名
     */
    private String consumerGroup = "pkb-consumer-group";

    /**
     * 发送超时时间（毫秒）
     */
    private Integer sendTimeout = 3000;

    /**
     * 重试次数
     */
    private Integer retryTimes = 2;
}
