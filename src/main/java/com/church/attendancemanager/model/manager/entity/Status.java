package com.church.attendancemanager.model.manager.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Status {
	PUNCTUAL,
	LATE,
	ABSENT,
	UNKNOWN
}
