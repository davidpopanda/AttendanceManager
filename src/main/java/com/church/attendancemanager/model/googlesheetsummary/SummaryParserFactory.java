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
	private final KidSummaryParser kidSummaryParser;

	@Nonnull
	private final TeenSummaryParser teenSummaryParser;

	@Nonnull
	private final AdultSummaryParser adultSummaryParser;

	@Nonnull
	private final ElderSummaryParser elderSummaryParser;

	public AbstractSummaryParser getParser(final SummaryType type, final Grade grade, final Sheets service,
			final DateTimeFormatter formatter) {
		switch (type) {
		case MAIN:
			mainSummaryParser.setFormatter(formatter);
			mainSummaryParser.setService(service);
			return mainSummaryParser;
		case GRADE:
			return getGradeParser(grade, service, formatter);
		default:
			throw new IllegalStateException("No Parser support for type: " + type);
		}
	}

	private AbstractSummaryParser getGradeParser(final Grade grade, final Sheets service,
			final DateTimeFormatter formatter) {
		switch (grade) {
		case KID:
			kidSummaryParser.setGrade(grade);
			kidSummaryParser.setFormatter(formatter);
			kidSummaryParser.setService(service);
			return kidSummaryParser;
		case TEEN:
			teenSummaryParser.setGrade(grade);
			teenSummaryParser.setFormatter(formatter);
			teenSummaryParser.setService(service);
			return teenSummaryParser;
		case ADULT:
			adultSummaryParser.setGrade(grade);
			adultSummaryParser.setFormatter(formatter);
			adultSummaryParser.setService(service);
			return adultSummaryParser;
		case ELDER:
			elderSummaryParser.setGrade(grade);
			elderSummaryParser.setFormatter(formatter);
			elderSummaryParser.setService(service);
			return elderSummaryParser;
		default:
			throw new IllegalStateException("No Parser support for grade: " + grade);

		}
	}
}
