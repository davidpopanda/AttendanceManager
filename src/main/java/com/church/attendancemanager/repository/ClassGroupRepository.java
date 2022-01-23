package com.church.attendancemanager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.church.attendancemanager.model.manager.entity.ClassGroup;

@Repository
public interface ClassGroupRepository extends JpaRepository<ClassGroup, Integer> {
	Optional<ClassGroup> findByClassNameAndYear(String className, Integer year);
}
