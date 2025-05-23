

    package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.EnseignentEntity;
import com.university.deptmgmt.department_management_backend.model.ReunionEntity;
import com.university.deptmgmt.department_management_backend.model.etat;
import com.university.deptmgmt.department_management_backend.service.ReunionService;
import org.hibernate.mapping.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

    @RestController
    @RequestMapping("/reunions")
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



        @GetMapping("/{id}")
        public ResponseEntity<ReunionEntity> getReunionById(@PathVariable Long id) {
            ReunionEntity reunion = reunionService.getReunionById(id);
            if (reunion != null) {
                return ResponseEntity.ok(reunion);
            } else {
                return ResponseEntity.notFound().build();
            }
        }
        @GetMapping
        public ResponseEntity<List<ReunionEntity>> getAllReunions() {
            return ResponseEntity.ok(reunionService.getAllReunions());
        }


       /* @PutMapping("/{id}/etat")
        public ResponseEntity<ReunionEntity> updateEtat(@PathVariable Long id, @RequestBody etat nouveauEtat) {
            ReunionEntity reunion = reunionService.getReunionById(id);
            if (reunion == null) {
                return ResponseEntity.notFound().build();
            }
            reunion.setEtat(nouveauEtat);
            ReunionEntity updatedReunion = reunionService.creerReunion(reunion);  // save with new state
            return ResponseEntity.ok(updatedReunion);
        }
*/

        @PutMapping("/{id}/etat")
        public ResponseEntity<ReunionEntity> updateEtat(@PathVariable Long id, @RequestBody etat nouveauEtat) {
            try {
                ReunionEntity updatedReunion = reunionService.updateReunionEtat(id, nouveauEtat);
                return ResponseEntity.ok(updatedReunion);
            } catch (RuntimeException e) {
                return ResponseEntity.notFound().build();
            }
        }


        @GetMapping("/etat/{etat}")
        public ResponseEntity<List<ReunionEntity>> getReunionsByStatus(@PathVariable String etat) {
            if (etat.equalsIgnoreCase("toutes")) {
                return ResponseEntity.ok(reunionService.getAllReunions());
            }

            try {
                return ResponseEntity.ok(reunionService.getReunionsByStatus(com.university.deptmgmt.department_management_backend.model.etat.valueOf(etat)));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }



        @GetMapping("/derniere")
        public ResponseEntity<ReunionEntity> getDerniereReunion() {
            ReunionEntity reunion = reunionService.getDerniereReunion();
            if (reunion != null) {
                return ResponseEntity.ok(reunion);
            } else {
                return ResponseEntity.notFound().build();
            }
        }



    }


