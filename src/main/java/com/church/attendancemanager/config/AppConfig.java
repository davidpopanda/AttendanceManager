package com.church.attendancemanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.church.attendancemanager.helper.Mapper;

@Configuration
public class AppConfig {
	@Bean
	public Mapper getMapper() {
		return new Mapper();
	}
}
