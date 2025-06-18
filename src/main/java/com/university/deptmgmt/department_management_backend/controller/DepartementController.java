package com.university.deptmgmt.department_management_backend.controller;


import com.university.deptmgmt.department_management_backend.dto.DepartmentDto;
import com.university.deptmgmt.department_management_backend.repository.DepartementRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/departements")
public class DepartementController {

    private final DepartementRepository departementRepository;

    public DepartementController(DepartementRepository departementRepository) {
        this.departementRepository = departementRepository;
    }

    @GetMapping
    public List<DepartmentDto> getAllDepartments() {
        return departementRepository.findAll().stream()
                .map(dept -> new DepartmentDto(dept.getId(), dept.getName()))
                .collect(Collectors.toList());
    }
}
