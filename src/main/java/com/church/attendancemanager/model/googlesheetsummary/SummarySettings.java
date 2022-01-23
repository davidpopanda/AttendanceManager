package com.church.attendancemanager.model.googlesheetsummary;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class SummarySettings {
	@Value("${main.summary.id}")
	public static final String MAIN_SUMMARY_ID = null;

	@Value("${main.summary.range}")
	public static final String MAIN_SUMMARY_RANGE = null;

	@Value("${kid.summary.id}")
	public static final String KID_SUMMARY_ID = null;

	@Value("${kid.summary.range}")
	public static final String KID_SUMMARY_RANGE = null;

	@Value("${teen.summary.id}")
	public static final String TEEN_SUMMARY_ID = null;

	@Value("${teen.summary.range}")
	public static final String TEEN_SUMMARY_RANGE = null;

	@Value("${adult.summary.id}")
	public static final String ADULT_SUMMARY_ID = null;

	@Value("${adult.summary.range}")
	public static final String ADULT_SUMMARY_RANGE = null;

	@Value("${elder.summary.id}")
	public static final String ELDER_SUMMARY_ID = null;

	@Value("${elder.summary.range}")
	public static final String ELDER_SUMMARY_RANGE = null;

}
