package com.church.attendancemanager.service;

import com.church.attendancemanager.helper.Mapper;
import com.church.attendancemanager.model.dto.PersonDTO;
import com.church.attendancemanager.model.entity.Person;
import com.church.attendancemanager.repository.PersonRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class PersonService {
    @Autowired
    PersonRepository personRepository;

    @Autowired
    private Mapper mapper;

    public List<Person> getAllPerson() {
        List<Person> personList =  personRepository.findAll();
        if(CollectionUtils.isEmpty(personList)){
            log.warn("No Person in the system");
            throw new EntityNotFoundException("No Person in the system");
        }
        return personList;
    }

    public Optional<Person> getPersonByEnName(String enName) {
        return personRepository.findByEnName(enName);
    }

    public Person createPerson(PersonDTO personDTO) {
        if (personDTO == null || personDTO.getCnName() == null || personDTO.getCnName().isEmpty()) {
            log.error("Person cnName cannot be null");
            throw new IllegalArgumentException("Person cnName cannot be null");
        }
        Optional<Person> person = personRepository.findByCnName(personDTO.getCnName());
        if (person.isEmpty()) {
            log.info("Saving new Person, cnName: {}", personDTO.getCnName());
            return personRepository.save(mapper.toPerson(personDTO));
        }
        log.warn("Person already exists, cnName: {}, id: {} ", person.get().getCnName(), person.get().getId());
        throw new EntityExistsException("Person already exists, " + person.get());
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
