package com.church.attendancemanager.controller;

import com.church.attendancemanager.model.dto.PersonDTO;
import com.church.attendancemanager.model.entity.Person;
import com.church.attendancemanager.service.PersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;
import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping(path = "/person")
public class PersonController {
    @Autowired
    private PersonService personService;

    @GetMapping(path = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Person>> getAllPerson() {
        List<Person> person;
        try {
            person = personService.getAllPerson();
        } catch (EntityNotFoundException e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(person, HttpStatus.OK);
    }

    @GetMapping()
    public ResponseEntity<Person> getPersonByEnName(@RequestParam(value = "enName", required = false, defaultValue = "") final String enName) {
        Optional<Person> person = personService.getPersonByEnName(enName);
        return person.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping(path = "/add", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> addPerson(@RequestBody PersonDTO personDTO) {
        Person person;
        try {
            person = personService.createPerson(personDTO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (EntityExistsException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
        if (person != null) {
            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(person.getId())
                    .toUri();
            return ResponseEntity.created(location).body(person.toString());
        }
        return ResponseEntity.internalServerError().body("Fatal, check server log");

    }

    @DeleteMapping(path = "/delete")
    public ResponseEntity<String> deletePerson(@RequestParam(value = "id", required = true) final Integer id) {
        try {
            personService.deletePerson(id);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }

        return ResponseEntity.ok().body("Delete person with id: " + id);
    }

}
