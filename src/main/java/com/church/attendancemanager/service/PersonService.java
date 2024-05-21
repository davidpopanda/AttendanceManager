package com.church.attendancemanager.service;

import java.util.List;
import java.util.Optional;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.church.attendancemanager.helper.Mapper;
import com.church.attendancemanager.model.manager.entity.Person;
import com.church.attendancemanager.repository.PersonRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@Profile("database")
public class PersonService {
	@Autowired
	PersonRepository personRepository;

	@Autowired
	private Mapper mapper;

	public List<Person> getAllPerson() {
		List<Person> personList = personRepository.findAll();
		if (CollectionUtils.isEmpty(personList)) {
			log.warn("No Person in the system");
			throw new EntityNotFoundException("No Person in the system");
		}
		return personList;
	}

	public Optional<Person> getPersonByEnName(String enName) {
		return personRepository.findByEnName(enName);
	}

	public Person createPerson(Person person) {
		if (person == null || person.getCnName() == null || person.getCnName().isEmpty()) {
			log.error("Person cnName cannot be null");
			throw new IllegalArgumentException("Person cnName cannot be null");
		}
		Optional<Person> personDB = personRepository.findByCnName(person.getCnName());
		if (personDB.isEmpty()) {
			log.info("Saving new Person, cnName: {}", person.getCnName());
			return personRepository.save(person);
		}
		log.warn("Person already exists, cnName: {}, id: {} ", personDB.get().getCnName(), personDB.get().getId());
		throw new EntityExistsException("Person already exists, " + personDB.get());
	}

	public void deletePerson(Integer id) {
		if (personRepository.existsById(id)) {
			log.info("Deleting person with id: {}", id);
			personRepository.deleteById(id);
			return;
		}
		log.warn("Person with id: {} does not exist", id);
		throw new EntityNotFoundException("Person with id: " + id + " does not exist");

	}
}
