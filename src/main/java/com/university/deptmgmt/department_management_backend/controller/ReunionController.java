

    package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.EnseignentEntity;
import com.university.deptmgmt.department_management_backend.model.ReunionEntity;
import com.university.deptmgmt.department_management_backend.service.ReunionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

    @RestController
    @RequestMapping("reunions")
    @CrossOrigin(origins="http://localhost:3000")

    public class ReunionController {

        private final ReunionService reunionService;

        public ReunionController(ReunionService reunionService) {
            this.reunionService = reunionService;
        }

        @PostMapping
        public ResponseEntity<ReunionEntity> creerReunion(@RequestBody ReunionEntity reunion) {
            ReunionEntity saved = reunionService.creerReunion(reunion);
            return ResponseEntity.ok(saved);
        }

        @GetMapping("/enseignants")
        public ResponseEntity<List<EnseignentEntity>> getAllEnseignants() {
            return ResponseEntity.ok(reunionService.getAllEnseignants());
        }
    }


