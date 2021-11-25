package com.church.attendancemanager.model.entity;

import com.google.common.collect.ImmutableMap;

public class Mapping {
    public static ImmutableMap<Grade, String> gradeNameMap = ImmutableMap.of(
            Grade.KID, "兒童級",
            Grade.ADULT, "成青級",
            Grade.ELDER, "耆英級"
    );
}
