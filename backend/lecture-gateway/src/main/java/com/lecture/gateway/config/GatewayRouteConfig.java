package com.lecture.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 网关路由配置
 * <p>
 * 路由规则主要在 application.yml 中配置，
 * 此类用于补充需要编程式配置的复杂路由逻辑。
 */
@Configuration
public class GatewayRouteConfig {

    /**
     * 编程式路由配置（补充yml配置）
     * <p>
     * 可在此处添加需要特殊处理的路由规则，例如：
     * - 需要自定义断言条件的路由
     * - 需要复杂过滤器链的路由
     * - 需要动态路由的场景
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 认证服务路由
                .route("lecture-auth-route", r -> r
                        .path("/api/auth/**")
                        .filters(f -> f
                                .StripPrefix(1)
                                .addRequestHeader("X-Source", "gateway")
                        )
                        .uri("lb://lecture-auth")
                )
                // 用户服务路由
                .route("lecture-user-route", r -> r
                        .path("/api/user/**")
                        .filters(f -> f
                                .StripPrefix(1)
                                .addRequestHeader("X-Source", "gateway")
                        )
                        .uri("lb://lecture-user")
                )
                // 讲座服务路由
                .route("lecture-lecture-route", r -> r
                        .path("/api/lecture/**")
                        .filters(f -> f
                                .StripPrefix(1)
                                .addRequestHeader("X-Source", "gateway")
                        )
                        .uri("lb://lecture-lecture")
                )
                // 专家服务路由
                .route("lecture-expert-route", r -> r
                        .path("/api/expert/**")
                        .filters(f -> f
                                .StripPrefix(1)
                                .addRequestHeader("X-Source", "gateway")
                        )
                        .uri("lb://lecture-expert")
                )
                // 报名签到服务路由
                .route("lecture-enrollment-route", r -> r
                        .path("/api/enrollment/**")
                        .filters(f -> f
                                .StripPrefix(1)
                                .addRequestHeader("X-Source", "gateway")
                        )
                        .uri("lb://lecture-enrollment")
                )
                // 评价互动服务路由
                .route("lecture-review-route", r -> r
                        .path("/api/review/**")
                        .filters(f -> f
                                .StripPrefix(1)
                                .addRequestHeader("X-Source", "gateway")
                        )
                        .uri("lb://lecture-review")
                )
                // 数据统计服务路由
                .route("lecture-statistics-route", r -> r
                        .path("/api/statistics/**")
                        .filters(f -> f
                                .StripPrefix(1)
                                .addRequestHeader("X-Source", "gateway")
                        )
                        .uri("lb://lecture-statistics")
                )
                // 通知消息服务路由
                .route("lecture-notification-route", r -> r
                        .path("/api/notification/**")
                        .filters(f -> f
                                .StripPrefix(1)
                                .addRequestHeader("X-Source", "gateway")
                        )
                        .uri("lb://lecture-notification")
                )
                .build();
    }
}
