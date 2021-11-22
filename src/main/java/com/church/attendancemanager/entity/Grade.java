package com.church.attendancemanager.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Grade {
    KID,
    ADULT,
    ELDER,
    UNKNOWN;
}
