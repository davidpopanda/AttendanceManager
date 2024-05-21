package com.church.attendancemanager.service;

import java.util.List;
import java.util.Optional;

import javax.persistence.EntityExistsException;
import javax.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.church.attendancemanager.helper.Mapper;
import com.church.attendancemanager.model.manager.entity.ClassGroup;
import com.church.attendancemanager.repository.ClassGroupRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ClassGroupService {
	@Autowired(required = false)
	private ClassGroupRepository classGroupRepository;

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

	public ClassGroup createClassGroup(ClassGroup classGroup) {
		if (classGroup == null || classGroup.getClassName() == null || classGroup.getYear() == null) {
			log.error("ClassGroup class group name and year cannot be null");
			throw new IllegalArgumentException("ClassGroup cnName cannot be null");
		}
		Optional<ClassGroup> classGroupDB = classGroupRepository.findByClassNameAndYear(classGroup.getClassName(),
				classGroup.getYear());
		if (classGroupDB.isEmpty()) {
			log.info("Saving new ClassGroup, className: {}, year: {}", classGroup.getClassName(), classGroup.getYear());
			return classGroupRepository.save(classGroup);
		}
		log.warn("ClassGroup already exists, className: {}, year: {}, id: {} ", classGroupDB.get().getClassName(),
				classGroupDB.get().getYear(), classGroupDB.get().getId());
		throw new EntityExistsException("ClassGroup already exists, " + classGroupDB.get());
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
