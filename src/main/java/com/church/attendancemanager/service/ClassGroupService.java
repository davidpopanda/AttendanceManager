package com.church.attendancemanager.service;

import com.church.attendancemanager.helper.Mapper;
import com.church.attendancemanager.model.dto.ClassGroupDTO;
import com.church.attendancemanager.model.entity.ClassGroup;
import com.church.attendancemanager.repository.ClassGroupRepository;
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
public class ClassGroupService {
    @Autowired
    ClassGroupRepository classGroupRepository;

    @Autowired
    private Mapper mapper;

    public List<ClassGroup> getAllClassGroup() {
        List<ClassGroup> classGroupList = classGroupRepository.findAll();
        if (CollectionUtils.isEmpty(classGroupList)) {
            log.warn("No classGroup in the system");
            throw new EntityNotFoundException("No class group in the system");
        }
        return classGroupList;
    }

    public ClassGroup createClassGroup(ClassGroupDTO classGroupDTO) {
        if (classGroupDTO == null || classGroupDTO.getClassName() == null || classGroupDTO.getYear() == null) {
            log.error("ClassGroup class group name and year cannot be null");
            throw new IllegalArgumentException("ClassGroup cnName cannot be null");
        }
        Optional<ClassGroup> classGroup = classGroupRepository.findByClassNameAndYear(classGroupDTO.getClassName(), classGroupDTO.getYear());
        if (classGroup.isEmpty()) {
            log.info("Saving new ClassGroup, className: {}, year: {}", classGroupDTO.getClassName(), classGroupDTO.getYear());
            return classGroupRepository.save(mapper.toClassGroup(classGroupDTO));
        }
        log.warn("ClassGroup already exists, className: {}, year: {}, id: {} ", classGroupDTO.getClassName(), classGroupDTO.getYear(), classGroup.get().getId());
        throw new EntityExistsException("ClassGroup already exists, " + classGroup.get());
    }

    public void deleteClassGroup(Integer id) {
        if (classGroupRepository.existsById(id)) {
            log.info("Deleting classGroup with id: {}", id);
            classGroupRepository.deleteById(id);
            return;
        }
        log.warn("ClassGroup with id: {} does not exist", id);
        throw new EntityNotFoundException("ClassGroup with id: " + id + " does not exist");

    }
}
