package com.church.attendancemanager.model.manager;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Grade {
	KID("兒童級"),
	ADULT("成青級"),
	TEEN("少年級"),
	ELDER("長青級"),
	UNKNOWN("Unknown");

	public final String name;
}
