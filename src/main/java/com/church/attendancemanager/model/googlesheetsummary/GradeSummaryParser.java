package com.church.attendancemanager.model.googlesheetsummary;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import javax.annotation.Nonnull;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.church.attendancemanager.model.manager.Grade;
import com.church.attendancemanager.model.manager.dto.GradeSummary;
import com.church.attendancemanager.model.manager.dto.Summary;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;

import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@NoArgsConstructor(force = true)
@Slf4j
@Component
@Setter
public class GradeSummaryParser extends AbstractSummaryParser {
	private static final int CLASS_NAME_ROW_ID = 0;
	@Nonnull
	private Grade grade;
	@Nonnull
	private Sheets service;
	@Value("${summary.date.range}")
	private String summaryDateRange;
	@Value("${kid.summary.id}")
	private String kidSummaryId;
	@Value("${kid.summary.range}")
	private String kidSummaryRange;
	@Value("${teen.summary.id}")
	private String teenSummaryId;
	@Value("${teen.summary.range}")
	private String teenSummaryRange;
	@Value("${adult.summary.id}")
	private String adultSummaryId;
	@Value("${adult.summary.range}")
	private String adultSummaryRange;
	@Value("${elder.summary.id}")
	private String elderSummaryId;
	@Value("${elder.summary.range}")
	private String elderSummaryRange;
	@Value("${first.row.offset}")
	private int firstRowOffset;
	@Value("${first.sunday.date}")
	private String firstSundayDateStr;

	@Nonnull
	private DateTimeFormatter formatter;

	private String summaryId;
	private String summaryRange;
	private int currentRowNum;

	private int getRowOffsetByCurrentDate(final LocalDate date) {
		LocalDate firstSunday = LocalDate.parse(firstSundayDateStr, formatter);
		var diff = firstSunday.until(date, ChronoUnit.DAYS);
		return (int) (diff / 7);
	}

	private void setup(final LocalDate date) {
		currentRowNum = getRowOffsetByCurrentDate(date);
		currentRowNum += firstRowOffset;
		switch (grade) {
		case KID:
			summaryId = kidSummaryId;
			summaryRange = kidSummaryRange;
			break;
		case TEEN:
			summaryId = teenSummaryId;
			summaryRange = teenSummaryRange;
			break;
		case ADULT:
			summaryId = adultSummaryId;
			summaryRange = adultSummaryRange;
			break;
		case ELDER:
			summaryId = elderSummaryId;
			summaryRange = elderSummaryRange;
			break;
		default:
			throw new IllegalStateException("Does not support grade: " + grade);
		}
	}

	@Override
	public Summary getSummary(final LocalDate date) {
		log.info("Getting Summary for Grade: {}", grade.name);
		setup(date);
		ValueRange request;
		try {
			if (!(StringUtils.hasLength(summaryId) && StringUtils.hasLength(summaryRange))) {
				return GradeSummary.builder()
						.grade(grade)
						.errorMessage("No Summary for Grade: " + grade.name)
						.isError(true)
						.newStudents(List.of())
						.unfilledClasses(List.of())
						.build();
			}
			request = service.spreadsheets().values().get(summaryId, summaryRange).execute();
		} catch (IOException e) {
			e.printStackTrace();
			log.error("Failed to get Summary for Grade: {}, error: {}", grade.name, e.getMessage());
			return GradeSummary.builder()
					.grade(grade)
					.errorMessage("Failed to get Summary for Grade: " + grade.name)
					.isError(true)
					.newStudents(List.of())
					.unfilledClasses(List.of())
					.build();
		}
		List<List<Object>> sheet = request.getValues();
		GradeSummary gradeSummary;
		try {
			gradeSummary = parseSummarySheet(sheet);
		} catch (Exception e) {
			log.error("Error occurs when parsing Weekly Summary for grade: {}, error: {}", grade.name, e.getMessage());
			return GradeSummary.builder()
					.grade(grade)
					.errorMessage("Error occurs when parsing Weekly Summary for grade: " + grade.name)
					.isError(true)
					.newStudents(List.of())
					.unfilledClasses(List.of())
					.build();
		}
		log.info(gradeSummary.toString());
		return gradeSummary;
	}

	private GradeSummary parseSummarySheet(List<List<Object>> sheet) {
		ArrayList<String> classNames = new ArrayList<>();
		LinkedHashMap<String, Boolean> classNewStudentMap = new LinkedHashMap<>();
		int rowCount = 0;
		for (List<Object> row : sheet) {
			// Extract Title Row (with the class name)
			if (rowCount == CLASS_NAME_ROW_ID) {
				parseTitleRow(classNames, row);
			}
			// Parse Weekly Row
			if (rowCount == currentRowNum) {
				log.info("Parsing Weekly Row, rowNum:{}, row: {}", rowCount, row);
				parseWeeklyRow(classNames, classNewStudentMap, row);
			}
			rowCount += 1;
		}
		log.info("extracted newStudentCountsMap: {} ", classNewStudentMap);
		if (classNewStudentMap.size() == 0) {
			log.info("All class in Grade: {} is empty.", grade.name);
			for (String className : classNames) {
				classNewStudentMap.put(className, null);
			}
		}

		return parseSummary(classNewStudentMap);
	}

	private GradeSummary parseSummary(LinkedHashMap<String, Boolean> classNewStudentMap) {
		ArrayList<String> newStudentClass = new ArrayList<>();
		ArrayList<String> notFilledClass = new ArrayList<>();
		for (var entry : classNewStudentMap.entrySet()) {
			if (entry.getValue() == null) {
				notFilledClass.add(entry.getKey());
			} else if (entry.getValue()) {
				newStudentClass.add(entry.getKey());
			}
		}
		return GradeSummary.builder()
				.grade(grade)
				.newStudents(newStudentClass)
				.unfilledClasses(notFilledClass)
				.isError(false)
				.build();
	}

	private void parseTitleRow(ArrayList<String> classNames, List<Object> row) {
		for (Object value : row) {
			if (StringUtils.hasText((String) value)) {
				classNames.add((String) value);
			}
		}
		if (classNames.size() < 1) {
			log.error("No Class Found in Summary.");
			throw new IllegalStateException("No Class Found in Summary.");
		}
	}

	private void parseWeeklyRow(ArrayList<String> classNames, LinkedHashMap<String, Boolean> classNewStudentMap,
			List<Object> row) {
		int columnCount = 2;
		int classIndex = 0;
		for (Object value : row) {
			if (columnCount % 4 == 0) {
				String className = classNames.get(classIndex);
				Boolean hasNewStudent = null;
				if ("有".equals(value)) {
					hasNewStudent = true;
				} else if ("沒有".equals(value)) {
					hasNewStudent = false;
				}
				classNewStudentMap.put(className, hasNewStudent);
				classIndex += 1;
			}
			columnCount += 1;
		}
		// The class after class index has not filled, backfill the map.
		if (classIndex != classNames.size()) {
			for (int i = classIndex; i < classNames.size(); i += 1) {
				classNewStudentMap.put(classNames.get(i), null);
			}
		}
	}
}
