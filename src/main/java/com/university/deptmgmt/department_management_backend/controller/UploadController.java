package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.service.EnseignantService;
import com.university.deptmgmt.department_management_backend.service.FiliereService;
import com.university.deptmgmt.department_management_backend.service.ModuleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/upload")
public class UploadController {

    private final FiliereService filiereService;
    private final ModuleService moduleService;
    private final EnseignantService enseignantService;

    public UploadController(FiliereService filiereService, ModuleService moduleService, EnseignantService enseignantService) {
        this.filiereService = filiereService;
        this.moduleService = moduleService;
        this.enseignantService = enseignantService;
    }

    @PostMapping("/filiere")
    public ResponseEntity<String> uploadFiliere(@RequestParam("file") MultipartFile file) {
        try {
            filiereService.saveFromExcel(file);
            return ResponseEntity.ok("Filière importée avec succès");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Échec de l'importation de la filière");
        }
    }

    @PostMapping("/module")
    public ResponseEntity<String> uploadModule(@RequestParam("file") MultipartFile file) {
        try {
            moduleService.saveFromExcel(file);
            return ResponseEntity.ok("Module importé avec succès");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Échec de l'importation du module");
        }
    }

    @PostMapping("/enseignant")
    public ResponseEntity<String> uploadEnseignant(@RequestParam("file") MultipartFile file) {
        try {
            enseignantService.saveFromExcel(file);
            return ResponseEntity.ok("Enseignant importé avec succès");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Échec de l'importation de l'enseignant");
        }
    }
}
