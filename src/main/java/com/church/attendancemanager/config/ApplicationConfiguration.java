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

	@Profile("2023A")
	@PropertySource("classpath:application.properties")
	@PropertySource("classpath:application-2023A.properties")
	@Configuration(value = "envProfile", proxyBeanMethods = false)
	static class EnvProfile2023A {

	}

	@Profile("2023B")
	@PropertySource("classpath:application.properties")
	@PropertySource("classpath:application-2023B.properties")
	@Configuration(value = "envProfile", proxyBeanMethods = false)
	static class EnvProfile2023B {

	}

	@Profile("2024A")
	@PropertySource("classpath:application.properties")
	@PropertySource("classpath:application-2024A.properties")
	@Configuration(value = "envProfile", proxyBeanMethods = false)
	static class EnvProfile2024A {

	}

	@Profile("2024B")
	@PropertySource("classpath:application.properties")
	@PropertySource("classpath:application-2024B.properties")
	@Configuration(value = "envProfile", proxyBeanMethods = false)
	static class EnvProfile2024B {

	}

	@Profile("2025A")
	@PropertySource("classpath:application.properties")
	@PropertySource("classpath:application-2025A.properties")
	@Configuration(value = "envProfile", proxyBeanMethods = false)
	static class EnvProfile2025A {

	}

	@Profile("2025B")
	@PropertySource("classpath:application.properties")
	@PropertySource("classpath:application-2025B.properties")
	@Configuration(value = "envProfile", proxyBeanMethods = false)
	static class EnvProfile2025B {

	}

	@Profile("2026A")
	@PropertySource("classpath:application.properties")
	@PropertySource("classpath:application-2026A.properties")
	@Configuration(value = "envProfile", proxyBeanMethods = false)
	static class EnvProfile2026A {

	}

	@Profile("2026B")
	@PropertySource("classpath:application.properties")
	@PropertySource("classpath:application-2026A.properties")
	@Configuration(value = "envProfile", proxyBeanMethods = false)
	static class EnvProfile2026B {

	}
}
