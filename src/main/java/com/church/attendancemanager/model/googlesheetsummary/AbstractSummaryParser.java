package com.church.attendancemanager.model.googlesheetsummary;

import java.time.LocalDate;

import org.springframework.data.util.Pair;

public abstract class AbstractSummaryParser {

	public abstract Pair<String, Boolean> getSummaryMessage(final LocalDate currentDate);
}
