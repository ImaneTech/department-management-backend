package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.dto.DepartmentDto;
import com.university.deptmgmt.department_management_backend.model.Departement;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.service.DepartementService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/departements")
@CrossOrigin(origins = "http://localhost:3000")
public class DepartementController {
    private static final Logger logger = LoggerFactory.getLogger(DepartementController.class);
    private final DepartementService departementService;

    public DepartementController(DepartementService departementService) {
        this.departementService = departementService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Departement> createDepartement(@RequestBody Departement departement, 
                                                       @AuthenticationPrincipal User user) {
        logger.info("Creating new departement for user: {}", user.getEmail());
        return ResponseEntity.ok(departementService.addDepartement(departement, user));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<DepartmentDto>> getAllDepartments(@AuthenticationPrincipal User user) {
        logger.info("Getting all departments for user: {}", user.getEmail());
        return ResponseEntity.ok(departementService.getAllDepartments(user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Departement> getDepartementById(@PathVariable Long id,
                                                        @AuthenticationPrincipal User user) {
        logger.info("Getting departement with id: {} for user: {}", id, user.getEmail());
        return ResponseEntity.ok(departementService.getDepartementById(id, user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Departement> updateDepartement(@PathVariable Long id,
                                                       @RequestBody Departement departementDetails,
                                                       @AuthenticationPrincipal User user) {
        logger.info("Updating departement with id: {} for user: {}", id, user.getEmail());
        return ResponseEntity.ok(departementService.updateDepartement(id, departementDetails, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteDepartement(@PathVariable Long id,
                                                @AuthenticationPrincipal User user) {
        logger.info("Deleting departement with id: {} for user: {}", id, user.getEmail());
        departementService.deleteDepartement(id, user);
        return ResponseEntity.ok().build();
    }
}
