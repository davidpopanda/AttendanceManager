package com.church.attendancemanager.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javax.annotation.Nonnull;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.church.attendancemanager.model.manager.dto.WeeklySummary;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceService {

	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	@Nonnull
	final private GoogleSheetService googleSheetService;

	@Nonnull
	final private TwilioWhatsappService whatsappService;

	private static Boolean isWeeklySummaryCompleted = false;

	@Value("${force.send.summary:false}")
	private boolean isForceSendSummary;

	public String sendSummaryMessage(boolean isForce, LocalDate date) {
		final WeeklySummary weeklySummary = getWeeklySummary(date);
		boolean isForceSend = isForceSendSummary || isForce;
		if (isWeeklySummaryCompleted && !isForceSend) {
			log.info("Weekly Summary is completed, no summary will be sent again.");
			return weeklySummary.toString();
		}
		whatsappService.sendMessageToAll(weeklySummary.toString());
		isWeeklySummaryCompleted = weeklySummary.isComplete();

		log.info("Finished Sending Summary");
		return weeklySummary.toString();
	}

	public WeeklySummary getWeeklySummary(LocalDate requestedDate) {
		log.info("Generating Weekly Summary");
		// Use current date as default
		if (requestedDate == null) {
			requestedDate = LocalDate.now();
		}
		log.info("Current date time: {}", formatter.format(requestedDate));
		return googleSheetService.getWeeklySummary(requestedDate);
	}

	public String getWeeklySummaryMessage(LocalDate requestedDate) {
		WeeklySummary weeklySummary = getWeeklySummary(requestedDate);
		return weeklySummary.toString();
	}

	public Boolean getIsWeeklySummaryCompleted() {
		return isWeeklySummaryCompleted;
	}

	public Boolean resetIsCompletedStatus() {
		log.info("Resetting isWeeklySummaryCompleted to false");
		isWeeklySummaryCompleted = false;
		return isWeeklySummaryCompleted;
	}

	public void forceComplete() {
		isWeeklySummaryCompleted = true;
	}
}
