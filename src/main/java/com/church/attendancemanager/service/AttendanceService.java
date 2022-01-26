package com.church.attendancemanager.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.annotation.Nonnull;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceService {
	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy");
	@Nonnull
	final private GoogleSheetService googleSheetService;
	@Nonnull
	final private TwilioWhatsappService whatsappService;

	public void sendSummary() {
		log.info("Sending Summary");
		LocalDate currentDate = LocalDate.now();
		log.info("Current date time: {}", formatter.format(currentDate));
		String weeklyMainSummaryMessage = googleSheetService.getWeeklySummaryMessage(currentDate);
		whatsappService.sendMessageToAll(weeklyMainSummaryMessage);
		log.info("Finished Sending Summary");
	}

}
