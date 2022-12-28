package com.church.attendancemanager.model.manager.dto;

import java.time.LocalDate;
import java.util.List;

import org.springframework.util.StringUtils;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@SuperBuilder
public class WeeklySummary {
	private LocalDate date;
	private List<GradeSummary> gradeSummaryList;
	private MainSummary mainSummary;
	private Boolean isSuccess;
	private String errorMessage;

	public boolean isComplete() {
		if (!isSuccess) {
			return false;
		}
		for (GradeSummary summary : gradeSummaryList) {
			if (!summary.isComplete()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public String toString() {
		StringBuilder message = new StringBuilder();
		for (GradeSummary summary : gradeSummaryList) {
			String summaryText = summary.toString();
			if (!StringUtils.hasLength(summaryText)) {
				continue;
			}
			message.append(summaryText);
			message.append("\n");
			message.append("-------------\n");
		}
		if (mainSummary == null) {
			message.append("Main Summary Cannot be parsed.");
		} else if (mainSummary.isError()) {
			if (mainSummary.getErrorMessage() != null) {
				message.append(mainSummary.getErrorMessage());
			} else {
				message.append("Main Summary Cannot be parsed.");
			}
		} else {
			message.append(mainSummary.getMainSummaryMessage());
		}
		return message.toString();
	}
}
