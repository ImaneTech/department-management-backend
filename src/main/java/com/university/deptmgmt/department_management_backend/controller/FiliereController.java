package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
    public FiliereEntity createFiliere(@RequestBody FiliereEntity filiere) {
        return filiereRepository.save(filiere);
    }

    // Read
    @GetMapping
    public List<FiliereEntity> getAllFilieres() {
        return filiereRepository.findAll();
    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<FiliereEntity> updateFiliere(@PathVariable Long id, @RequestBody FiliereEntity filiereDetails) {
        Optional<FiliereEntity> optionalFiliere = filiereRepository.findById(id);
        if (optionalFiliere.isPresent()) {
            FiliereEntity filiere = optionalFiliere.get();
            filiere.setCode(filiereDetails.getCode());
            filiere.setNom(filiereDetails.getNom());
            filiere.setCycle(filiereDetails.getCycle());
            filiere.setEtat(filiereDetails.getEtat());
            filiere.setNombreSemestre(filiereDetails.getNombreSemestre());
            filiere.setCapacite(filiereDetails.getCapacite());
            filiere.setNiveauAdmission(filiereDetails.getNiveauAdmission());
            filiere.setDateCreation(filiereDetails.getDateCreation());
            filiere.setResponsable(filiereDetails.getResponsable());
            filiere.setDepartement(filiereDetails.getDepartement());
            filiere.setDescription(filiereDetails.getDescription());
            return ResponseEntity.ok(filiereRepository.save(filiere));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFiliere(@PathVariable Long id) {
        if (filiereRepository.existsById(id)) {
            filiereRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
