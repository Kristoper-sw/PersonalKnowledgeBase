package com.pkb.rag.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

/**
 * RAG服务安全配置
 * 允许内部服务调用，无需认证
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .csrf().disable()  // 禁用CSRF，因为这是内部服务调用
            .authorizeRequests()
                .antMatchers("/api/rag/**").permitAll()  // 允许所有RAG API调用
                .antMatchers("/actuator/**").permitAll()  // 允许健康检查
                .anyRequest().authenticated()  // 其他请求需要认证
            .and()
            .httpBasic().disable()  // 禁用HTTP Basic认证
            .formLogin().disable();  // 禁用表单登录
    }
}
