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

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Getter
@Setter
@Slf4j
public class GradeSummaryParser extends AbstractSummaryParser {

	@Nonnull
	private final Grade grade;

	@Nonnull
	private final Sheets service;

	@Nonnull
	private final DateTimeFormatter formatter;

	@Override
	public String getSummaryMessage(final LocalDate currentDate) {
		log.info("Getting Summary for Grade: {}", grade);
		ValueRange response = null;
		try {
			response = service.spreadsheets()
					.values()
					.get(SummarySettings.MAIN_SUMMARY_ID, SummarySettings.MAIN_SUMMARY_RANGE)
					.execute();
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
