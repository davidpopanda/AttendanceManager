package com.church.attendancemanager.model.entity;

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
