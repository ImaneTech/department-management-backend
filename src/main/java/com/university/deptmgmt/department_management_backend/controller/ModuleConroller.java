package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.ModuleEntity;
import com.university.deptmgmt.department_management_backend.repository.ModuleRepository;
import com.university.deptmgmt.department_management_backend.service.ModuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/modules")
@CrossOrigin(origins="http://localhost:3000")
public class ModuleConroller {

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private ModuleRepository moduleRepository;


    @PostMapping
    public ResponseEntity<?> addModule(@RequestBody ModuleEntity module) {
        try {
            ModuleEntity savedModule = moduleService.addModule(module);
            return new ResponseEntity<>(savedModule, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            // Retourner un code d'erreur si la validation échoue
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public List<ModuleEntity> getAllModules() {
        return moduleService.getAllModules();
    }


    // GET /api/modules/{id} → retourne un module par ID
    @GetMapping("/{id}")
    public ResponseEntity<ModuleEntity> getModuleById(@PathVariable Long id) {
        return moduleRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteModule(@PathVariable Long id) {
        boolean deleted = moduleService.deleteModule(id);
        if (deleted) {
            return ResponseEntity.ok("Module supprimé avec succès.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Module non trouvé.");
        }
    }



}