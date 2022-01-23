package com.church.attendancemanager.helper;

import com.church.attendancemanager.model.manager.dto.ClassGroupDTO;
import com.church.attendancemanager.model.manager.dto.PersonDTO;
import com.church.attendancemanager.model.manager.entity.ClassGroup;
import com.church.attendancemanager.model.manager.entity.Person;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class Mapper {
	public Person toPerson(PersonDTO personDTO) {
		return Person.builder()
				.cnName(personDTO.getCnName())
				.enName(personDTO.getEnName())
				.sex(personDTO.getSex())
				.phoneNum(personDTO.getPhoneNum())
				.build();
	}

	public ClassGroup toClassGroup(ClassGroupDTO classGroupDTO) {
		return ClassGroup.builder()
				.className(classGroupDTO.getClassName())
				.endDate(classGroupDTO.getEndDate())
				.grade(classGroupDTO.getGrade())
				.startDate(classGroupDTO.getStartDate())
				.students(classGroupDTO.getStudents())
				.year(classGroupDTO.getYear())
				.teachers(classGroupDTO.getTeachers())
				.build();
	}
}
