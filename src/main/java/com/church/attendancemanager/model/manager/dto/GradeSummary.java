package com.church.attendancemanager.model.manager.dto;

import java.util.List;
import java.util.Map;

import com.church.attendancemanager.model.manager.Grade;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@SuperBuilder
@Data
public class GradeSummary extends Summary {
	private Grade grade;
	private String gradeName;
	private int studentCount;
	private int teacherCount;
	private int total;
	private List<String> unfilledClasses;
	private List<String> classWithNewStudents;
	private Map<String, List<String>> newStudentMap;
	private boolean hasNewStudent;
	private boolean isShow = true;

	public boolean isComplete() {
		return isEmpty() || (unfilledClasses.isEmpty() && !isError());
	}

	@Override
	public String toString() {
		if (isEmpty()) {
			return "";
		}
		StringBuilder message = new StringBuilder();
		message.append(grade.getName());
		message.append("\n");

		if (isError()) {
			message.append(getErrorMessage());
			return message.toString();
		}

		message.append("未點: ");
		if (unfilledClasses.isEmpty()) {
			message.append("冇");
		} else {
			for (String name : unfilledClasses) {
				message.append(name);
				message.append(" ");
			}
		}
		message.append("\n新同學:");
		if (classWithNewStudents.isEmpty()) {
			message.append("冇");
		} else {
			for (String name : classWithNewStudents) {
				message.append(name);
				message.append(" ");
			}
		}
		return message.toString();
	}
}
