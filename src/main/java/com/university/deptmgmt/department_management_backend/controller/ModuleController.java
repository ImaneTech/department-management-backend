package com.university.deptmgmt.department_management_backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.deptmgmt.department_management_backend.model.ModuleEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import com.university.deptmgmt.department_management_backend.repository.ModuleRepository;
import com.university.deptmgmt.department_management_backend.service.FiliereService;
import com.university.deptmgmt.department_management_backend.service.ModuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/modules")
@CrossOrigin(origins = "http://localhost:3000")
public class ModuleController {
    private static final Logger logger = LoggerFactory.getLogger(ModuleController.class);
    private final ModuleRepository moduleRepository;
    private final ModuleService moduleService;

    @Autowired
    public ModuleController(ModuleRepository moduleRepository, ModuleService moduleService) {
        this.moduleRepository = moduleRepository;
        this.moduleService = moduleService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ModuleEntity> createModule(@RequestBody ModuleEntity module,
                                                   @AuthenticationPrincipal User user) {
        logger.info("Creating new module for user: {}", user.getEmail());
        return ResponseEntity.ok(moduleService.addModule(module, user));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ModuleEntity>> getAllModules(@AuthenticationPrincipal User user) {
        logger.info("Getting all modules for user: {}", user.getEmail());
        return ResponseEntity.ok(moduleService.getAllModules(user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ModuleEntity> getModuleById(@PathVariable Long id,
                                                    @AuthenticationPrincipal User user) {
        logger.info("Getting module with id: {} for user: {}", id, user.getEmail());
        return ResponseEntity.ok(moduleService.getModuleById(id, user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ModuleEntity> updateModule(@PathVariable Long id,
                                                   @RequestBody ModuleEntity moduleDetails,
                                                   @AuthenticationPrincipal User user) {
        logger.info("Updating module with id: {} for user: {}", id, user.getEmail());
        return ResponseEntity.ok(moduleService.updateModule(id, moduleDetails, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteModule(@PathVariable Long id,
                                           @AuthenticationPrincipal User user) {
        logger.info("Deleting module with id: {} for user: {}", id, user.getEmail());
        moduleService.deleteModule(id, user);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/import")
    public ResponseEntity<?> importModules(@RequestBody List<ModuleEntity> modules) {
        try {
            List<ModuleEntity> savedModules = moduleService.importModules(modules);
            return ResponseEntity.ok(savedModules);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Erreur lors de l'import: " + e.getMessage());
        }
    }
}