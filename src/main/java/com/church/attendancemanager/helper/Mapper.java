package com.church.attendancemanager.helper;

import com.church.attendancemanager.model.dto.PersonDTO;
import com.church.attendancemanager.model.entity.Person;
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
}
