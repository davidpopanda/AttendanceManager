package com.church.attendancemanager.model.googlesheetsummary;

import java.time.format.DateTimeFormatter;

import javax.annotation.Nonnull;

import org.springframework.stereotype.Component;

import com.church.attendancemanager.model.manager.entity.Grade;
import com.google.api.services.sheets.v4.Sheets;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class SummaryParserFactory {

	@Nonnull
	private final MainSummaryParser mainSummaryParser;

	@Nonnull
	private final GradeSummaryParser gradeSummaryParser;

	public AbstractSummaryParser getParser(final SummaryType type, final Grade grade, final Sheets service,
			final DateTimeFormatter formatter, final int currentRowNum) {
		switch (type) {
		case MAIN:
			mainSummaryParser.setFormatter(formatter);
			mainSummaryParser.setService(service);
			return mainSummaryParser;
		case GRADE:
			gradeSummaryParser.setGrade(grade);
			gradeSummaryParser.setFormatter(formatter);
			gradeSummaryParser.setService(service);
			gradeSummaryParser.setCurrentRowNum(currentRowNum);
			return gradeSummaryParser;
		default:
			throw new IllegalStateException("No Parser support for type: " + type);
		}
	}
}
