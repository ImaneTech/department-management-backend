package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.service.EnseignantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/enseignants")
@CrossOrigin(origins = "http://localhost:3000")
public class EnseignantController {
    private static final Logger logger = LoggerFactory.getLogger(EnseignantController.class);
    private final EnseignantService enseignantService;

    public EnseignantController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EnseignantEntity> createEnseignant(@RequestBody EnseignantEntity enseignant,
                                                           @AuthenticationPrincipal User user) {
        logger.info("Creating new enseignant for user: {}", user.getEmail());
        return ResponseEntity.ok(enseignantService.addEnseignant(enseignant, user));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<EnseignantEntity>> getAllEnseignants(@AuthenticationPrincipal User user) {
        logger.info("Getting all enseignants for user: {}", user.getEmail());
        return ResponseEntity.ok(enseignantService.getAllEnseignants(user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EnseignantEntity> getEnseignantById(@PathVariable Long id,
                                                            @AuthenticationPrincipal User user) {
        logger.info("Getting enseignant with id: {} for user: {}", id, user.getEmail());
        return ResponseEntity.ok(enseignantService.getEnseignantById(id, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteEnseignant(@PathVariable Long id,
                                               @AuthenticationPrincipal User user) {
        logger.info("Deleting enseignant with id: {} for user: {}", id, user.getEmail());
        enseignantService.deleteEnseignant(id, user);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EnseignantEntity> updateEnseignant(@PathVariable Long id,
                                                           @RequestBody EnseignantEntity enseignantDetails,
                                                           @AuthenticationPrincipal User user) {
        logger.info("Updating enseignant with id: {} for user: {}", id, user.getEmail());
        return ResponseEntity.ok(enseignantService.updateEnseignant(id, enseignantDetails, user));
    }

    @PostMapping("/import")
    public ResponseEntity<?> importEnseignants(@RequestBody List<EnseignantEntity> enseignants) {
        try {
            List<EnseignantEntity> savedEnseignants = enseignantService.importEnseignants(enseignants);
            return ResponseEntity.ok(savedEnseignants);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Erreur lors de l'import: " + e.getMessage());
        }
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getTeacherCount() {
        long count = enseignantService.getEnseignantCount();
        return ResponseEntity.ok(count);
    }
}
