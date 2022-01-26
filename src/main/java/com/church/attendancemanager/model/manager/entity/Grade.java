package com.church.attendancemanager.model.manager.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Grade {
	KID("兒童級"),
	ADULT("成青級"),
	TEEN("少年級"),
	ELDER("耆英級"),
	UNKNOWN("Unknown");

	public final String name;
}
