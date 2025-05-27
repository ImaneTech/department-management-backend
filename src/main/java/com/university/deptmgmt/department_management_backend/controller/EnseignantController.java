package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.service.EnseignantService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/enseignant")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class EnseignantController {


    @Autowired
    private EnseignantService enseignentService;

    @PostMapping
    public ResponseEntity<?> addEnseignent(@RequestBody EnseignantEntity enseignent) {
        try {
            EnseignantEntity saved = enseignentService.addEnseignent(enseignent);
            return new ResponseEntity<>(saved, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping
    public List<EnseignantEntity> getAllEnseignents() {
        return enseignentService.getAllEnseignents();
    }


    //  SUPPRESSION par ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEnseignent(@PathVariable Long id) {
        try {
            enseignentService.deleteEnseignent(id);
            return new ResponseEntity<>("Enseignant supprimé avec succès", HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
        }



    }

}
