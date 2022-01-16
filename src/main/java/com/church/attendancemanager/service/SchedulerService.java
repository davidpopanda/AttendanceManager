package com.church.attendancemanager.service;

import javax.annotation.Nonnull;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {
	@Nonnull
	final private AttendanceService attendanceService;

	private static final String HK_TIMEZONE = "GMT+8";

	@Scheduled(cron = "0 0 14,16,18,22 * * SUN", zone = HK_TIMEZONE)
	public void scheduleSendSummary() {
		log.info("Schedule job run Send Summary started");
		attendanceService.sendSummary();
		log.info("Schedule job run Send Summary finished");
	}
}
