package com.church.attendancemanager.model.googlesheetsummary;

import java.time.LocalDate;

import com.church.attendancemanager.model.manager.dto.Summary;
import org.springframework.data.util.Pair;

public abstract class AbstractSummaryParser {

	public abstract Summary getSummary(final LocalDate date);
}
