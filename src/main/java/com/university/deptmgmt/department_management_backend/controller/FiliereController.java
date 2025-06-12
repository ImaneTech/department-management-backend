package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import com.university.deptmgmt.department_management_backend.service.FiliereService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
@RestController
@RequestMapping("/filieres")
@CrossOrigin(origins = "http://localhost:3000")
public class FiliereController {

    private final FiliereRepository filiereRepository;
    private final FiliereService filiereService;

    @Autowired
    public FiliereController(FiliereRepository filiereRepository,FiliereService filiereService ) {
        this.filiereRepository = filiereRepository;
        this.filiereService  = filiereService;

    }

    @PostMapping
    public ResponseEntity<?> createFiliere(@RequestBody FiliereEntity filiere, @AuthenticationPrincipal User currentUser) {
        FiliereEntity saved = filiereService.addFiliere(filiere, currentUser);
        return ResponseEntity
                .ok()
                .body(Map.of("message", "Filière créée avec succès", "filiere", saved));
    }

    // Get by id
    @GetMapping("/{id}")
    public ResponseEntity<?> getFiliereById(@PathVariable Long id) {
        Optional<FiliereEntity> optionalFiliere = filiereRepository.findById(id);
        if (optionalFiliere.isPresent()) {
            return ResponseEntity.ok(optionalFiliere.get());
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Filière non trouvée avec l'id " + id));
        }
    }





    // Read
    @GetMapping
    public ResponseEntity<?> getAllFilieres() {
        List<FiliereEntity> all = filiereRepository.findAll();
        return ResponseEntity.ok(all);
    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFiliere(@PathVariable Long id, @RequestBody FiliereEntity filiereDetails) {
        Optional<FiliereEntity> optionalFiliere = filiereRepository.findById(id);
        if (optionalFiliere.isPresent()) {
            FiliereEntity filiere = optionalFiliere.get();

            if (filiereDetails.getCode() != null) filiere.setCode(filiereDetails.getCode());
            if (filiereDetails.getNom() != null) filiere.setNom(filiereDetails.getNom());
            if (filiereDetails.getCycle() != null) filiere.setCycle(filiereDetails.getCycle());
            if (filiereDetails.getEtat() != null) filiere.setEtat(filiereDetails.getEtat());
            if (filiereDetails.getNombreSemestre() != null) filiere.setNombreSemestre(filiereDetails.getNombreSemestre());
            if (filiereDetails.getCapacite() != null) filiere.setCapacite(filiereDetails.getCapacite());
            if (filiereDetails.getNiveauAdmission() != null) filiere.setNiveauAdmission(filiereDetails.getNiveauAdmission());
            if (filiereDetails.getDateCreation() != null) filiere.setDateCreation(filiereDetails.getDateCreation());
            if (filiereDetails.getResponsable() != null) filiere.setResponsable(filiereDetails.getResponsable());
            if (filiereDetails.getDepartement() != null) filiere.setDepartement(filiereDetails.getDepartement());
            if (filiereDetails.getDescription() != null) filiere.setDescription(filiereDetails.getDescription());

            FiliereEntity updated = filiereRepository.save(filiere);
            return ResponseEntity.ok(Map.of("message", "Filière mise à jour avec succès", "filiere", updated));
        } else {
            return ResponseEntity.status(404).body(Map.of("message", "Filière non trouvée avec l'id " + id));
        }
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFiliere(@PathVariable Long id) {
        if (filiereRepository.existsById(id)) {
            filiereRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Filière supprimée avec succès"));
        } else {
            return ResponseEntity.status(404).body(Map.of("message", "Filière non trouvée avec l'id " + id));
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

