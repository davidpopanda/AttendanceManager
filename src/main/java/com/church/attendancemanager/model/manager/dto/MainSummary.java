package com.church.attendancemanager.model.manager.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
public class MainSummary extends Summary {
	private String mainSummaryMessage;
	private Boolean isSuccess;
	private int totalStudentCount;
	private int totalTeacherCount;
	private int total;
}
