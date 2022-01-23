package com.church.attendancemanager.model.googlesheetsummary;

import java.time.format.DateTimeFormatter;

import com.church.attendancemanager.model.manager.entity.Grade;
import com.google.api.services.sheets.v4.Sheets;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class SummaryParserFactory {

	public static AbstractSummaryParser getParser(final SummaryType type, final Grade grade, final Sheets service,
			final DateTimeFormatter formatter) {
		switch (type) {
		case MAIN:
			return new MainSummaryParser(service, formatter);
		case GRADE:
			return new GradeSummaryParser(grade, service, formatter);
		default:
			throw new IllegalStateException("No Parser support for type: " + type);
		}

	}
}
