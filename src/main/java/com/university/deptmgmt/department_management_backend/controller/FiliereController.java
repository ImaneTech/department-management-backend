package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import com.university.deptmgmt.department_management_backend.service.FiliereService;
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
import java.util.Optional;

@RestController
@RequestMapping("/filieres")
@CrossOrigin(origins = "http://localhost:3000")
public class FiliereController {
    private static final Logger logger = LoggerFactory.getLogger(FiliereController.class);

    private final FiliereRepository filiereRepository;
    private final FiliereService filiereService;

    @Autowired
    public FiliereController(FiliereRepository filiereRepository, FiliereService filiereService) {
        this.filiereRepository = filiereRepository;
        this.filiereService = filiereService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> createFiliere(@RequestBody FiliereEntity filiere, @AuthenticationPrincipal User currentUser) {
        logger.debug("Creating filiere for user: {}", currentUser.getId());
        try {
        FiliereEntity saved = filiereService.addFiliere(filiere, currentUser);
        return ResponseEntity
                .ok()
                .body(Map.of("message", "Filière créée avec succès", "filiere", saved));
        } catch (Exception e) {
            logger.error("Error creating filiere: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la création de la filière"));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getFiliereById(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        logger.debug("Getting filiere {} for user: {}", id, currentUser.getId());
        try {
            Optional<FiliereEntity> optionalFiliere = filiereService.getFiliereById(id, currentUser);
        if (optionalFiliere.isPresent()) {
            return ResponseEntity.ok(optionalFiliere.get());
        } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Vous n'avez pas accès à cette filière ou elle n'existe pas"));
            }
        } catch (Exception e) {
            logger.error("Error getting filiere: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la récupération de la filière"));
        }
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getAllFilieres(@AuthenticationPrincipal User currentUser) {
        logger.debug("Getting all filieres for user: {}", currentUser.getId());
        try {
            List<FiliereEntity> filieres = filiereService.getAllFilieres(currentUser);
            return ResponseEntity.ok(filieres);
        } catch (Exception e) {
            logger.error("Error getting filieres: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la récupération des filières"));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateFiliere(@PathVariable Long id, 
                                         @RequestBody FiliereEntity filiere,
                                         @AuthenticationPrincipal User currentUser) {
        logger.debug("Updating filiere {} for user: {}", id, currentUser.getId());
        try {
            FiliereEntity updated = filiereService.updateFiliere(id, filiere, currentUser);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            logger.error("Error updating filiere: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la mise à jour de la filière"));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> deleteFiliere(@PathVariable Long id, @AuthenticationPrincipal User currentUser) {
        logger.debug("Deleting filiere {} for user: {}", id, currentUser.getId());
        try {
            filiereService.deleteFiliere(id, currentUser);
            return ResponseEntity.ok(Map.of("message", "Filière supprimée avec succès"));
        } catch (Exception e) {
            logger.error("Error deleting filiere: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la suppression de la filière"));
        }
    }

    @PostMapping("/import")
    public ResponseEntity<?> importFilieres(@RequestBody List<FiliereEntity> filieres) {
        try {
            List<FiliereEntity> savedFilieres = filiereService.importFilieres(filieres);
            return ResponseEntity.ok(savedFilieres);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Erreur lors de l'import: " + e.getMessage());
        }
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getFiliereCount() {
        long count = filiereService.getFiliereCount();
        return ResponseEntity.ok(count);
    }
}

