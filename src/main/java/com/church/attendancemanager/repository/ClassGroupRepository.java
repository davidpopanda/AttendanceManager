package com.church.attendancemanager.repository;

import com.church.attendancemanager.model.entity.ClassGroup;
import com.church.attendancemanager.model.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClassGroupRepository extends JpaRepository<ClassGroup, Integer> {
    Optional<ClassGroup> findByClassNameAndYear(String className, Integer year);
}
