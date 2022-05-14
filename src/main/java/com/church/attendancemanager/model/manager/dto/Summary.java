package com.church.attendancemanager.model.manager.dto;

import java.time.LocalDate;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
public class Summary {
	private Boolean isError;
	private String errorMessage;
}
