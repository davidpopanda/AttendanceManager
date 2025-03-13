package com.church.attendancemanager.helper;

import java.time.LocalDate;

public class Utils {
	public static LocalDate findClosestPastSunday(LocalDate date) {
		// Get the day of the week (0 = Sunday, 1 = Monday, ..., 6 = Saturday)
		int dayOfWeek = date.getDayOfWeek().getValue();

		// If the given date is Sunday, return the same date.
		if (dayOfWeek == 7) {
			return date; // Since LocalDate uses 7 for Sunday
		}

		// Calculate how many days to subtract to reach the last Sunday
		// days to subtract to get to the previous Sunday
		return date.minusDays(dayOfWeek);
	}
}
