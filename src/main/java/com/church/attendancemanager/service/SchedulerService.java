package com.church.attendancemanager.service;

import java.time.LocalDate;

import javax.annotation.Nonnull;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {
	private static final String HK_TIMEZONE = "GMT+8";
	@Nonnull
	final private AttendanceService attendanceService;

	@Scheduled(cron = "${schedule.send.summary}", zone = HK_TIMEZONE)
	public void scheduleSendSummary() {
		log.info("Schedule job run SendSummary started");
		attendanceService.sendSummaryMessage(false, LocalDate.now());
		log.info("Schedule job run SendSummary finished");
	}

	@Scheduled(cron = "${reset.weekly.summary.status}", zone = HK_TIMEZONE)
	public void resetWeeklySummaryIsCompletedStatus() {
		log.info("Resetting Weekly Summary IsCompleted Status to false");
		attendanceService.resetIsCompletedStatus();
		log.info("Reset Weekly Summary isCompleted status done.");
	}

}
