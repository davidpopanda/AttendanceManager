package com.church.attendancemanager.config;

import com.church.attendancemanager.helper.Mapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    @Bean
    public Mapper getMapper() {
        return new Mapper();
    }
}