package com.church.attendancemanager;

import com.church.attendancemanager.config.TwilioConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication()
@EnableConfigurationProperties(TwilioConfig.class)
public class AttendanceManagerApplication {
	public static void main(String[] args) {
		SpringApplication.run(AttendanceManagerApplication.class, args);
	}
}
