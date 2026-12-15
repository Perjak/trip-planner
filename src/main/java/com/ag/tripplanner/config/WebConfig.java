package com.ag.tripplanner.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")                        // 对哪些路径生效
                .allowedOrigins("http://localhost:5173")      // 允许的前端来源(Vite默认端口)
                .allowedMethods("GET", "POST")
                .allowedHeaders("*");
    }
}
