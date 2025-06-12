package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.service.EnseignantService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/enseignant")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class EnseignantController {


    @Autowired
    private EnseignantService enseignantService;

    @PostMapping
    public ResponseEntity<?> addEnseignant(@RequestBody EnseignantEntity enseignant,
                                           @AuthenticationPrincipal User currentUser) {
        try {
            EnseignantEntity saved = enseignantService.addEnseignant(enseignant, currentUser);
            return new ResponseEntity<>(
                    Map.of("message", "Enseignant créé avec succès", "enseignant", saved),
                    HttpStatus.CREATED
            );
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(Map.of("error", e.getMessage()), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public List<EnseignantEntity> getAllEnseignants() {
        return enseignantService.getAllEnseignants();
    }

    //  Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getEnseignantById(@PathVariable Long id) {
        Optional<EnseignantEntity> enseignantOpt = enseignantService.getEnseignantById(id);
        if (enseignantOpt.isPresent()) {
            return new ResponseEntity<>(enseignantOpt.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Enseignant non trouvé avec l'id : " + id, HttpStatus.NOT_FOUND);
        }
    }

    //  SUPPRESSION par ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEnseignant(@PathVariable Long id) {
        try {
            enseignantService.deleteEnseignent(id);
            return new ResponseEntity<>("Enseignant supprimé avec succès", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }

    }
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEnseignant(@PathVariable Long id, @RequestBody EnseignantEntity enseignantDetails) {
        try {
            EnseignantEntity updated = enseignantService.updateEnseignant(id, enseignantDetails);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>("Erreur lors de la modification", HttpStatus.INTERNAL_SERVER_ERROR);
        }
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
