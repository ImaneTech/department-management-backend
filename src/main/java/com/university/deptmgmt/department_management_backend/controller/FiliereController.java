package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
@RestController
@RequestMapping("/filieres")
@CrossOrigin(origins = "http://localhost:3000")
public class FiliereController {

    private final FiliereRepository filiereRepository;

    @Autowired
    public FiliereController(FiliereRepository filiereRepository) {
        this.filiereRepository = filiereRepository;
    }

    // Create
    @PostMapping
    public ResponseEntity<?> createFiliere(@RequestBody FiliereEntity filiere) {
        FiliereEntity saved = filiereRepository.save(filiere);
        return ResponseEntity
                .ok()
                .body(Map.of("message", "Filière créée avec succès", "filiere", saved));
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
}
