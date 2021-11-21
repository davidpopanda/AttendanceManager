package com.church.attendancemanager.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Sex {
    Male(0),
    Female(1),
    Unknown(-1);

    private final int value;
}
