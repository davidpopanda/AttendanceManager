package com.church.attendancemanager.model.googlesheetsummary;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.annotation.Nonnull;

import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Slf4j
public class MainSummaryParser extends AbstractSummaryParser {

	@Nonnull
	protected final Sheets service;

	@Nonnull
	protected final DateTimeFormatter formatter;

	@Override
	public String getSummaryMessage(final LocalDate currentDate) {
		log.info("Getting weekly main summary");
		ValueRange response;
		try {
			response = service.spreadsheets()
					.values()
					.get(SummarySettings.MAIN_SUMMARY_ID, SummarySettings.MAIN_SUMMARY_RANGE)
					.execute();
		} catch (IOException e) {
			e.printStackTrace();
			log.error("Failed to get Main Summary, error: {}", e.getMessage());
			return "Failed to get Main Summary";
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
