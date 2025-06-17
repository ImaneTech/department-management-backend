package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.dto.DepartmentDto;
import com.university.deptmgmt.department_management_backend.model.Departement;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.repository.DepartementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepartementService {
    private static final Logger logger = LoggerFactory.getLogger(DepartementService.class);
    private final DepartementRepository departementRepository;

    public DepartementService(DepartementRepository departementRepository) {
        this.departementRepository = departementRepository;
    }

    @Transactional
    public Departement addDepartement(Departement departement, User user) {
        logger.info("Adding new departement: {} for user: {}", departement.getName(), user.getEmail());
        departement.setUser(user);
        return departementRepository.save(departement);
    }

    public List<DepartmentDto> getAllDepartments(User user) {
        logger.info("Getting all departments for user: {}", user.getEmail());
        List<Departement> departements = departementRepository.findByUser(user);
        return departements.stream()
                .map(dept -> new DepartmentDto(dept.getId(), dept.getName()))
                .collect(Collectors.toList());
    }

    public Departement getDepartementById(Long id, User user) {
        logger.info("Getting departement with id: {} for user: {}", id, user.getEmail());
        return departementRepository.findById(id)
                .filter(dept -> dept.getUser().equals(user))
                .orElseThrow(() -> new RuntimeException("Departement not found or access denied"));
    }

    @Transactional
    public Departement updateDepartement(Long id, Departement departementDetails, User user) {
        logger.info("Updating departement with id: {} for user: {}", id, user.getEmail());
        Departement departement = getDepartementById(id, user);
        departement.setName(departementDetails.getName());
        return departementRepository.save(departement);
    }

    @Transactional
    public void deleteDepartement(Long id, User user) {
        logger.info("Deleting departement with id: {} for user: {}", id, user.getEmail());
        Departement departement = getDepartementById(id, user);
        departementRepository.delete(departement);
    }
}
