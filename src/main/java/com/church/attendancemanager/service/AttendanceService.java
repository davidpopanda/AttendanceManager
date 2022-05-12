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

	private static Boolean isWeeklySummaryCompleted = false;

	@Value("${force.send.summary:false}")
	private boolean isForceSendSummary;

	public String sendSummary(boolean isForce, LocalDate date) {
		final Pair<String, Boolean> weeklyMainSummaryMessageIsDone = getSummary(date);
		log.info("Sending Summary");
		boolean isForceSend = isForceSendSummary || isForce;
		if (isWeeklySummaryCompleted && !isForceSend) {
			log.info("Weekly Summary is completed, no summary will be sent again.");
			return weeklyMainSummaryMessageIsDone.getFirst();
		}
		whatsappService.sendMessageToAll(weeklyMainSummaryMessageIsDone.getFirst());
		isWeeklySummaryCompleted = weeklyMainSummaryMessageIsDone.getSecond();

		log.info("Finished Sending Summary");
		return weeklyMainSummaryMessageIsDone.getFirst();
	}

	private Pair<String, Boolean> getSummary(LocalDate requestedDate) {
		log.info("Generating Summary");
		// Use current dat as default
		if (requestedDate == null) {
			requestedDate = LocalDate.now();
		}
		log.info("Current date time: {}", formatter.format(requestedDate));
		return googleSheetService.getWeeklySummaryMessage(requestedDate);
	}

	public String getSummaryMessage(LocalDate requestedDate) {
		Pair<String, Boolean> response = getSummary(requestedDate);
		return response.getFirst();
	}

	public Boolean getIsWeeklySummaryCompleted(){
		return isWeeklySummaryCompleted;
	}

	public Boolean resetIsCompletedStatus() {
		log.info("Resetting isWeeklySummaryCompleted to false");
		isWeeklySummaryCompleted = false;
		return isWeeklySummaryCompleted;
	}
}
