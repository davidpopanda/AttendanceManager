package com.church.attendancemanager.controller;

import com.church.attendancemanager.model.dto.ClassGroupDTO;
import com.church.attendancemanager.model.entity.ClassGroup;
import com.church.attendancemanager.service.ClassGroupService;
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

@RestController
@RequestMapping(path = "/classGroup")
public class ClassGroupController {
    @Autowired
    private ClassGroupService classGroupService;

    @GetMapping(path = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<ClassGroup>> getAllClassGroup() {
        List<ClassGroup> classGroup;
        try {
            classGroup = classGroupService.getAllClassGroup();
        } catch (EntityNotFoundException e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(classGroup, HttpStatus.OK);
    }

    @PostMapping(path = "/add", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> addClassGroup(@RequestBody ClassGroupDTO classGroupDTO) {
        ClassGroup classGroup;
        try {
            classGroup = classGroupService.createClassGroup(classGroupDTO);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (EntityExistsException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
        if (classGroup != null) {
            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(classGroup.getId())
                    .toUri();
            return ResponseEntity.created(location).body(classGroup.toString());
        }
        return ResponseEntity.internalServerError().body("Fatal, check server log");

    }

    @DeleteMapping(path = "/delete")
    public ResponseEntity<String> deleteClassGroup(@RequestParam(value = "id", required = true) final Integer id) {
        try {
            classGroupService.deleteClassGroup(id);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }

        return ResponseEntity.ok().body("Delete classGroup with id: " + id);
    }

}
