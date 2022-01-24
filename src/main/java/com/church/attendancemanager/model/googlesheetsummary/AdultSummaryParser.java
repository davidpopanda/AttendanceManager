package com.church.attendancemanager.model.googlesheetsummary;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.annotation.Nonnull;

import com.church.attendancemanager.model.manager.entity.Grade;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;

import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@NoArgsConstructor(force = true)
@Slf4j
@Component
@Setter
public class AdultSummaryParser extends GradeSummaryParser {
	@Nonnull
	private Grade grade;

	@Nonnull
	private Sheets service;

	@Nonnull
	private DateTimeFormatter formatter;

	@Value("${adult.summary.id}")
	private String summaryId;

	@Value("${adult.summary.range}")
	private String summaryRange;

	@Override
	public String getSummaryMessage(final LocalDate currentDate) {
		log.info("Getting Summary for Grade: {}", grade);
		ValueRange response;
		try {
			response = service.spreadsheets().values().get(summaryId, summaryRange).execute();
		} catch (IOException e) {
			e.printStackTrace();
			log.error("Failed to get Summary for Grade: {}, error: {}", grade, e.getMessage());
			return "Failed to get Summary for Grade: " + grade;
		}
		List<List<Object>> sheet = response.getValues();
		String message = null;

		for (List<Object> row : sheet) {
			LocalDate rowDate = LocalDate.parse(String.valueOf(row.get(0)), formatter);
			Period diff = Period.between(rowDate, currentDate);
			if (diff.getDays() < 7) {
				log.info("Matched past week Sunday, Date: {}", row.get(0));
				return "Weekly Summary\n" + row.get(16).toString();
			}
		}
		log.error("No weekly report matched by date, current date: {}", currentDate);
		return message;
	}

	@Override
	public void checkIsFilled() {

	}
}
