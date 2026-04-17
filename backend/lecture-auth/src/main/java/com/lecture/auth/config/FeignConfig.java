package com.lecture.auth.config;

import feign.Logger;
import feign.Request;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Feign客户端配置
 */
@Configuration
public class FeignConfig {

    /**
     * Feign日志级别
     */
    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }

    /**
     * Feign请求配置
     */
    @Bean
    public Request.Options requestOptions() {
        return new Request.Options(
                5L, TimeUnit.SECONDS,  // 连接超时
                30L, TimeUnit.SECONDS,  // 读取超时
                true                    // 跟随重定向
        );
    }
}
