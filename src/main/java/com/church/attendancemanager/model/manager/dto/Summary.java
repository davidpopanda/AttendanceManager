package com.church.attendancemanager.model.manager.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
public class Summary {
	private boolean isError;
	private String errorMessage;
	private boolean isEmpty;
}
