package com.church.attendancemanager.model.manager.dto;

import java.util.Date;
import java.util.List;

import com.church.attendancemanager.model.manager.entity.Grade;
import com.church.attendancemanager.model.manager.entity.Person;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
