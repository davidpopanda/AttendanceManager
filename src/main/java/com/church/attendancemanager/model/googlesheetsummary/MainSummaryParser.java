package com.church.attendancemanager.model.googlesheetsummary;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.annotation.Nonnull;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;

import com.church.attendancemanager.model.manager.dto.MainSummary;
import com.church.attendancemanager.model.manager.dto.Summary;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;

import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@NoArgsConstructor(force = true)
@Slf4j
@Component
@Setter
public class MainSummaryParser extends AbstractSummaryParser {

	@Nonnull
	private Sheets service;

	@Nonnull
	private DateTimeFormatter formatter;

	@Value("${main.summary.id}")
	private String summaryId;

	@Value("${main.summary.range}")
	private String summaryRange;

	private LocalDate summaryDate;

	private Pair<String, Boolean> getSummaryMessage(final LocalDate currentDate) {
		log.info("Getting weekly Main summary");
		ValueRange response;
		try {
			response = service.spreadsheets().values().get(summaryId, summaryRange).execute();
		} catch (IOException e) {
			e.printStackTrace();
			log.error("Failed to get Main Summary, error: {}", e.getMessage());
			return Pair.of("Failed to get Main Summary", false);
		}
		List<List<Object>> sheet = response.getValues();
		String message = null;
		try {
			for (List<Object> row : sheet) {
				LocalDate rowDate = LocalDate.parse(String.valueOf(row.get(0)), formatter);
				Period diff = Period.between(rowDate, currentDate);

				if (diff.getMonths() == 0 && diff.getDays() < 7) {
					log.info("Matched past week Sunday Summary, Date: {}", row.get(0));
					message = "Weekly Summary\n" + row.get(16).toString();
					summaryDate = LocalDate.parse(String.valueOf(row.get(0)), formatter);
					log.info(message);
					return Pair.of(message, true);
				}
			}
		} catch (Exception e) {
			log.error("Error occurs when parsing Weekly Main Summary. Error: {}", e.getMessage());
			message = "Error occurs when parsing Weekly Main Summary";
		}
		log.error("No weekly report matched by date, current date: {}", currentDate);
		if (message == null) {
			message = "Error occurs when parsing Weekly Main Summary for date: " + currentDate;
		}
		return Pair.of(message, false);
	}

	@Override
	public Summary getSummary(LocalDate date) {
		Pair<String, Boolean> summaryMessagePair = getSummaryMessage(date);
		boolean isSuccess = summaryMessagePair.getSecond();
		String message = null;
		String errorMessage = null;
		if (isSuccess) {
			message = summaryMessagePair.getFirst();
		} else {
			errorMessage = summaryMessagePair.getFirst();
		}
		return MainSummary.builder()
				.date(summaryDate)
				.mainSummaryMessage(message)
				.isComplete(isSuccess)
				.isError(!isSuccess)
				.errorMessage(errorMessage)
				.build();
	}
}
