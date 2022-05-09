package com.church.attendancemanager.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.annotation.Nonnull;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.Pair;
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

	public static Boolean isWeeklySummaryCompleted = false;

	@Value("${force.send.summary:false}")
	private boolean isForceSendSummary;

	public void sendSummary() {
		if (isWeeklySummaryCompleted || isForceSendSummary) {
			log.info("Weekly Summary is completed, no summary will be sent again.");
			return;
		}
		log.info("Generating Summary");
		final LocalDate currentDate = LocalDate.now();
		log.info("Current date time: {}", formatter.format(currentDate));
		final Pair<String, Boolean> weeklyMainSummaryMessageIsDone = googleSheetService
				.getWeeklySummaryMessage(currentDate);
		isWeeklySummaryCompleted = weeklyMainSummaryMessageIsDone.getSecond();
		log.info("Sending Summary");
		whatsappService.sendMessageToAll(weeklyMainSummaryMessageIsDone.getFirst());
		log.info("Finished Sending Summary");
	}

}
