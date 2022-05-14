package com.church.attendancemanager.model.manager.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
public class MainSummary extends Summary {
	private LocalDate date;
	private String mainSummaryMessage;
	private Boolean isComplete;
}
