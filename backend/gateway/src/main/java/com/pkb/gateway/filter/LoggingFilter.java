package com.pkb.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 网关日志过滤器
 * 记录请求头信息，用于调试Authorization头传递问题
 */
@Slf4j
@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // 记录请求信息
        log.info("网关收到请求: {} {}", request.getMethod(), request.getURI());
        
        // 记录Authorization头
        String authHeader = request.getHeaders().getFirst("Authorization");
        if (authHeader != null) {
            log.info("网关收到Authorization头: {}", authHeader);
        } else {
            log.warn("网关未收到Authorization头");
        }
        
        // 记录所有请求头
        request.getHeaders().forEach((name, values) -> {
            log.debug("请求头 {}: {}", name, values);
        });
        
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -1; // 高优先级，在其他过滤器之前执行
    }
}
