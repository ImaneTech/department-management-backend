package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.Filiere;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/filieres")
@CrossOrigin(origins = "http://localhost:3000")
public class FiliereController {

    private final FiliereRepository filiereRepository;

    @Autowired
    public FiliereController(FiliereRepository filiereRepository) {
        this.filiereRepository = filiereRepository;
    }

    // Create
    @PostMapping
    public Filiere createFiliere(@RequestBody Filiere filiere) {
        return filiereRepository.save(filiere);
    }

    // Read
    @GetMapping
    public List<Filiere> getAllFilieres() {
        return filiereRepository.findAll();
    }

    // Update
    @PutMapping("/{id}")
    public ResponseEntity<Filiere> updateFiliere(@PathVariable Long id, @RequestBody Filiere filiereDetails) {
        Optional<Filiere> optionalFiliere = filiereRepository.findById(id);
        if (optionalFiliere.isPresent()) {
            Filiere filiere = optionalFiliere.get();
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
