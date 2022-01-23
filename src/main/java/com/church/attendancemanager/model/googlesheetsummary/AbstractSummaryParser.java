package com.church.attendancemanager.model.googlesheetsummary;

import java.io.IOException;
import java.time.LocalDate;

public abstract class AbstractSummaryParser {

	public abstract String getSummaryMessage(final LocalDate currentDate);

	public abstract void checkIsFilled();
}
