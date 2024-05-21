package com.church.attendancemanager.repository;

import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.church.attendancemanager.model.manager.entity.AttendanceRecord;

@Repository
@Profile("database")
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Integer> {

}
