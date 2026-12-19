package com.skywins.Job.Application.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {

    @Bean
    public JwtFilter jwtFilter(com.skywins.Job.Application.user.UserRepository users){
        return new JwtFilter(users);
    }
}
