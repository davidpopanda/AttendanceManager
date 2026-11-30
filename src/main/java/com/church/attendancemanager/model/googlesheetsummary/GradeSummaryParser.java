package com.church.attendancemanager.model.googlesheetsummary;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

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
	@Value("${kid.count.column.range}")
	private String kidCountColumnRange;
	@Value("${kid.show.enable}")
	private boolean kidShowEnable;

	@Value("${teen.summary.id}")
	private String teenSummaryId;
	@Value("${teen.summary.range}")
	private String teenSummaryRange;
	@Value("${teen.count.column.range}")
	private String teenCountColumnRange;
	@Value("${teen.show.enable}")
	private boolean teenShowEnable;

	@Value("${adult.summary.id}")
	private String adultSummaryId;
	@Value("${adult.summary.range}")
	private String adultSummaryRange;
	@Value("${adult.count.column.range}")
	private String adultCountColumnRange;
	@Value("${adult.show.enable}")
	private boolean adultShowEnable;

	@Value("${elder.summary.id}")
	private String elderSummaryId;
	@Value("${elder.summary.range}")
	private String elderSummaryRange;
	@Value("${elder.count.column.range}")
	private String elderCountColumnRange;
	@Value("${elder.show.enable}")
	private boolean elderShowEnable;

	@Value("${first.row.offset}")
	private int firstRowOffset;
	@Value("${first.sunday.date}")
	private String firstSundayDateStr;

	@Nonnull
	private DateTimeFormatter formatter;

	private String summaryId;
	private String summaryRange;
	private String countColumnRange;
	private int currentRowNum;
	private boolean isShow;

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
			countColumnRange = kidCountColumnRange;
			isShow = kidShowEnable;
			break;
		case TEEN:
			summaryId = teenSummaryId;
			summaryRange = teenSummaryRange;
			countColumnRange = teenCountColumnRange;
			isShow = teenShowEnable;
			break;
		case ADULT:
			summaryId = adultSummaryId;
			summaryRange = adultSummaryRange;
			countColumnRange = adultCountColumnRange;
			isShow = adultShowEnable;
			break;
		case ELDER:
			summaryId = elderSummaryId;
			summaryRange = elderSummaryRange;
			countColumnRange = elderCountColumnRange;
			isShow = elderShowEnable;
			break;
		default:
			throw new IllegalStateException("Does not support grade: " + grade);
		}
	}

	@Override
	public Summary getSummary(final LocalDate date) {
		log.info("Getting Summary for Grade: {}", grade.name);
		setup(date);
		if (!isShow) {
			log.warn("Grade: {} is disabled", grade.name);
			return GradeSummary.builder()
					.grade(grade)
					.gradeName(grade.name)
					.isEmpty(true)
					.unfilledClasses(List.of())
					.isShow(false)
					.build();
		}
		ValueRange requestForNewStudentRange;
		ValueRange requestForCountRange;
		try {
			if (!(StringUtils.hasLength(summaryId) && StringUtils.hasLength(summaryRange))) {
				throw new IllegalArgumentException("Summary ID and Range are mandatory");
			}
			requestForNewStudentRange = service.spreadsheets().values().get(summaryId, summaryRange).execute();
			requestForCountRange = service.spreadsheets().values().get(summaryId, countColumnRange).execute();
		} catch (IOException | IllegalArgumentException e) {
			log.error("Failed to get Summary for Grade: {}, error: {}", grade.name, e.getMessage());
			return GradeSummary.builder()
					.grade(grade)
					.gradeName(grade.name)
					.errorMessage("Failed to get Summary for Grade: " + grade.name)
					.isError(true)
					.isShow(true)
					.build();
		}
		List<List<Object>> newStudentSheet = requestForNewStudentRange.getValues();
		List<List<Object>> countSheet = requestForCountRange.getValues();
		GradeSummary gradeSummary;
		try {
			gradeSummary = parseSummarySheet(newStudentSheet, countSheet);
		} catch (Exception e) {
			log.error("Error occurs when parsing Weekly Summary for grade: {}, error: {}", grade.name, e.getMessage());
			return GradeSummary.builder()
					.grade(grade)
					.gradeName(grade.name)
					.errorMessage("Error occurs when parsing Weekly Summary for grade: " + grade.name)
					.isError(true)
					.isShow(true)
					.classWithNewStudents(List.of())
					.unfilledClasses(List.of())
					.build();
		}
		log.info(gradeSummary.toString());
		return gradeSummary;
	}

	private GradeSummary parseSummarySheet(List<List<Object>> newStudentSheet, List<List<Object>> countSheet) {
		// Parse Grade Count
		List<Object> rowContent = countSheet.get(currentRowNum);
		int teacherCount = Integer.parseInt((String) rowContent.get(0));
		int studentCount = Integer.parseInt((String) rowContent.get(1));
		int total = Integer.parseInt((String) rowContent.get(2));

		// Parse Class - New Student Map
		ArrayList<String> classNames = new ArrayList<>();
		LinkedHashMap<String, Boolean> classHasNewStudentMap = new LinkedHashMap<>();
		LinkedHashMap<String, List<String>> classNewStudentNameMap = new LinkedHashMap<>();
		int rowCount = 0;
		for (List<Object> row : newStudentSheet) {
			// Extract Title Row (with the class name)
			if (rowCount == CLASS_NAME_ROW_ID) {
				parseTitleRow(classNames, row);
			}
			// Parse Weekly Row
			if (rowCount == currentRowNum) {
				log.info("Parsing Weekly Row, rowNum:{}, row: {}", rowCount, row);
				parseWeeklyRow(classNames, classHasNewStudentMap, classNewStudentNameMap, row);
			}
			rowCount += 1;
		}
		log.info("extracted newStudentCountsMap: {} ", classHasNewStudentMap);

		/*
		 * To fix a bug: If the last class in the list is not filled, the
		 * columns will not be parsed from the sheet even if it is in the range
		 * (since the cells are empty). So that class will be missed and never
		 * processed.
		 */
		for (String className : classNames) {
			if (classHasNewStudentMap.get(className) == null) {
				log.info(
						"Class {} is empty in Grade: {} is empty when parsing the new student columns. Back filling the newStudent collection for this class",
						className, grade.name);
				classHasNewStudentMap.put(className, null);
			}
		}

		ArrayList<String> classWithNewStudent = new ArrayList<>();
		ArrayList<String> notFilledClass = new ArrayList<>();
		for (var entry : classHasNewStudentMap.entrySet()) {
			if (entry.getValue() == null) {
				notFilledClass.add(entry.getKey());
			} else if (entry.getValue()) {
				classWithNewStudent.add(entry.getKey());
			}
		}
		return GradeSummary.builder()
				.grade(grade)
				.gradeName(grade.name)
				.teacherCount(teacherCount)
				.studentCount(studentCount)
				.total(total)
				.classWithNewStudents(classWithNewStudent)
				.unfilledClasses(notFilledClass)
				.newStudentMap(classNewStudentNameMap)
				.hasNewStudent(!classNewStudentNameMap.isEmpty())
				.isShow(true)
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

	private void parseWeeklyRow(ArrayList<String> classNames, LinkedHashMap<String, Boolean> classHasNewStudentMap,
			LinkedHashMap<String, List<String>> classNewStudentNameMap, List<Object> row) {
		int columnCount = 0;
		int classIndex = -1;
		for (Object value : row) {
			if (columnCount % 4 == 0) {
				classIndex += 1;
			}
			if ((columnCount - 2) % 4 == 0) {
				String className = classNames.get(classIndex);
				Boolean hasNewStudent = null;
				if ("有".equals(value)) {
					hasNewStudent = true;
				} else if ("沒有".equals(value)) {
					hasNewStudent = false;
				}
				classHasNewStudentMap.put(className, hasNewStudent);
			}
			if ((columnCount - 3) % 4 == 0) {
				String names = value.toString();
				if (names.isEmpty()) {
					columnCount += 1;
					continue;
				}
				String className = classNames.get(classIndex);
				List<String> separatedNames = Arrays.stream(names.split("，"))
						.map(String::trim)
						.collect(Collectors.toList());
				classNewStudentNameMap.put(className, separatedNames);
			}
			columnCount += 1;
		}
	}
}
