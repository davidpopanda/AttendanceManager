package com.church.attendancemanager.repository;

import com.church.attendancemanager.model.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Integer> {
    Optional<Person> findByEnName(String enName);
    Optional<Person> findByCnName(String cnName);
}
