package com.church.attendancemanager.model.dto;

import com.church.attendancemanager.model.entity.Grade;
import com.church.attendancemanager.model.entity.Person;
import com.church.attendancemanager.model.entity.Sex;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.ManyToMany;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassGroupDTO {

    private String className;

    private List<Person> students;

    private List<Person> teachers;

    private Integer year;

    private Date startDate;

    private Date endDate;

    private Grade grade;
}
