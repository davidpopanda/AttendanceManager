package com.church.attendancemanager.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;

@DependsOn("envProfile")
@Configuration(proxyBeanMethods = false)
public class ApplicationConfiguration {
	@Profile("2022")
	@PropertySource("classpath:application.properties")
	@PropertySource("classpath:application-2022.properties")
	@Configuration(value = "envProfile", proxyBeanMethods = false)
	static class EnvProfile2022 {

	}

	@Profile("2023")
	@PropertySource("classpath:application.properties")
	@PropertySource("classpath:application-2022.properties")
	@Configuration(value = "envProfile", proxyBeanMethods = false)
	static class EnvProfile2023 {

	}
}
