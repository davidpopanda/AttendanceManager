package com.church.attendancemanager;

import com.church.attendancemanager.model.entity.Attendance;
import com.church.attendancemanager.model.entity.AttendanceRecord;
import com.church.attendancemanager.model.entity.ClassGroup;
import com.church.attendancemanager.model.entity.Grade;
import com.church.attendancemanager.model.entity.Person;
import com.church.attendancemanager.model.entity.Sex;
import com.church.attendancemanager.model.entity.Status;
import com.church.attendancemanager.repository.AttendanceRecordRepository;
import com.church.attendancemanager.repository.AttendanceRepository;
import com.church.attendancemanager.repository.ClassGroupRepository;
import com.church.attendancemanager.repository.PersonRepository;
import com.church.attendancemanager.service.GoogleSheetService;
import com.church.attendancemanager.service.WhatsappService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;


@Slf4j
@Component
@RequiredArgsConstructor
public class AttendanceManager {
    @Nonnull
    final private GoogleSheetService googleSheetService;

    @Nonnull
    final private WhatsappService whatsappService;

    @Nonnull
    final PersonRepository personRepository;

    @Nonnull
    final ClassGroupRepository classGroupRepository;

    @Nonnull
    final AttendanceRepository attendanceRepository;

    @Nonnull
    final AttendanceRecordRepository attendanceRecordRepository;


    @EventListener(ApplicationReadyEvent.class)
    public void main() {
//        dbTest();
//        whatsappService.sendMessageTest();
        try {
            String message = googleSheetService.getSummary();
            whatsappService.sendMessageToAll(message);
        } catch (IOException | GeneralSecurityException e) {
            e.printStackTrace();
        }
    }

    private void dbTest() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Person ingrid = Person.builder()
                    .enName("ingrid")
                    .cnName("ingrid")
                    .sex(Sex.Female)
                    .build();
            personRepository.save(ingrid);
            ClassGroup classGroup = ClassGroup.builder()
                    .className("Bible class")
                    .grade(Grade.ADULT)
                    .startDate(simpleDateFormat.parse("2021-01-01"))
                    .endDate(simpleDateFormat.parse("2021-12-31"))
                    .students(List.of(ingrid))
                    .year(2021)
                    .build();
            classGroupRepository.save(classGroup);
            Attendance attendance = Attendance.builder()
                    .person(ingrid)
                    .date(simpleDateFormat.parse("2021-11-21"))
                    .status(Status.PUNCTUAL)
                    .build();
            attendanceRepository.save(attendance);
            AttendanceRecord record = AttendanceRecord.builder()
                    .classGroup(classGroup)
                    .attendance(List.of(attendance))
                    .applicant("David")
                    .newStudentNum(0)
                    .subTeacherNum(0)
                    .fillDate(simpleDateFormat.parse("2021-11-23"))
                    .classDate(simpleDateFormat.parse("2021-11-21"))
                    .build();
            attendanceRecordRepository.save(record);
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

}
