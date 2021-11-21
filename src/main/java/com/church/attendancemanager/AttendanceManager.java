package com.church.attendancemanager;

import com.church.attendancemanager.entity.Person;
import com.church.attendancemanager.entity.Sex;
import com.church.attendancemanager.repository.PersonRepository;
import com.church.attendancemanager.service.GoogleSheetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.GeneralSecurityException;

@Slf4j
@Component
public class AttendanceManager {
    @Autowired
    private GoogleSheetService googleSheetService;

    @Autowired
    private PersonRepository personRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void main() {
        try {
            Person ingrid = Person.builder()
                    .name("ingrid")
                    .sex(Sex.Female.getValue())
                    .build();
            personRepository.save(ingrid);
            log.info("added ingird");
            googleSheetService.test();
        } catch (IOException | GeneralSecurityException e) {
            e.printStackTrace();
        }
    }
}
