package com.church.attendancemanager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import com.church.attendancemanager.repository.AttendanceRecordRepository;
import com.church.attendancemanager.repository.AttendanceRepository;
import com.church.attendancemanager.repository.ClassGroupRepository;
import com.church.attendancemanager.repository.PersonRepository;
import com.church.attendancemanager.service.AttendanceService;
import com.church.attendancemanager.service.GoogleSheetService;
import com.church.attendancemanager.service.TwilioWhatsappService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AttendanceManager {
	@Autowired(required = false)
	private PersonRepository personRepository;

	@Autowired(required = false)
	private ClassGroupRepository classGroupRepository;

	@Autowired(required = false)
	private AttendanceRepository attendanceRepository;

	@Autowired(required = false)
	private AttendanceRecordRepository attendanceRecordRepository;

	@Autowired
	private GoogleSheetService googleSheetService;

	@Autowired
	private TwilioWhatsappService whatsappService;

	@Autowired
	private AttendanceService attendanceService;

	@EventListener(ApplicationReadyEvent.class)
	public void main() {
		// dbTest();
		// whatsappService.sendMessageTest();
		// scheduleJobTest();
	}

//	private void dbTest() {
//		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
//		try {
//			Person ingrid = Person.builder().enName("ingrid").cnName("ingrid").sex(Sex.Female).build();
//			personRepository.save(ingrid);
//			ClassGroup classGroup = ClassGroup.builder()
//					.className("Bible class")
//					.grade(Grade.ADULT)
//					.startDate(simpleDateFormat.parse("2021-01-01"))
//					.endDate(simpleDateFormat.parse("2021-12-31"))
//					.students(List.of(ingrid))
//					.year(2021)
//					.build();
//			classGroupRepository.save(classGroup);
//			Attendance attendance = Attendance.builder()
//					.person(ingrid)
//					.date(simpleDateFormat.parse("2021-11-21"))
//					.status(Status.PUNCTUAL)
//					.build();
//			attendanceRepository.save(attendance);
//			AttendanceRecord record = AttendanceRecord.builder()
//					.classGroup(classGroup)
//					.attendance(List.of(attendance))
//					.applicant("David")
//					.newStudentNum(0)
//					.subTeacherNum(0)
//					.fillDate(simpleDateFormat.parse("2021-11-23"))
//					.classDate(simpleDateFormat.parse("2021-11-21"))
//					.build();
//			attendanceRecordRepository.save(record);
//		} catch (ParseException e) {
//			e.printStackTrace();
//		}
//	}

}
