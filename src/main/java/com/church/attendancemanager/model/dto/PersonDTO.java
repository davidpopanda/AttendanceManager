package com.church.attendancemanager.model.dto;

import com.church.attendancemanager.model.entity.Sex;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonDTO {
    private String enName;

    private String cnName;

    private Integer phoneNum;

    private Sex sex;
}
