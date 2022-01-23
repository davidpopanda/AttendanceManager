package com.church.attendancemanager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.church.attendancemanager.model.manager.entity.Person;

@Repository
public interface PersonRepository extends JpaRepository<Person, Integer> {
	Optional<Person> findByEnName(String enName);

	Optional<Person> findByCnName(String cnName);
}
