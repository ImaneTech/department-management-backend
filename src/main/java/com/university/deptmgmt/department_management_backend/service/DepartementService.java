package com.university.deptmgmt.department_management_backend.service;


import com.university.deptmgmt.department_management_backend.dto.DepartmentDto;
import com.university.deptmgmt.department_management_backend.model.Departement;
import com.university.deptmgmt.department_management_backend.repository.DepartementRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepartementService {

    private final DepartementRepository departementRepository;

    public DepartementService(DepartementRepository departementRepository) {
        this.departementRepository = departementRepository;
    }

    public List<DepartmentDto> getAllDepartments() {
        List<Departement> departements = departementRepository.findAll();
        return departements.stream()
                .map(dept -> new DepartmentDto(dept.getId(), dept.getName()))
                .collect(Collectors.toList());
    }
}
