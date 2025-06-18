package com.university.deptmgmt.department_management_backend.controller;
import com.university.deptmgmt.department_management_backend.dto.ReunionDto;
import com.university.deptmgmt.department_management_backend.dto.EtatDTO;
import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.ReunionEntity;
import com.university.deptmgmt.department_management_backend.repository.ReunionRepository;
import com.university.deptmgmt.department_management_backend.service.EmailService;
import com.university.deptmgmt.department_management_backend.service.ReunionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/reunions")
public class ReunionController {
    private static final Logger logger = LoggerFactory.getLogger(ReunionController.class);

    private final ReunionService reunionService;

    public ReunionController(ReunionService reunionService) {
        this.reunionService = reunionService;
    }

    @GetMapping("/enseignants")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<EnseignantEntity>> getAllEnseignants() {
        return ResponseEntity.ok(reunionService.getAllEnseignants());
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getReunionById(@PathVariable Long id) {
        logger.debug("Getting reunion with id: {}", id);
        try {
            ReunionEntity reunion = reunionService.getReunionById(id);
            if (reunion != null) {
                return ResponseEntity.ok(reunion);
            } else {
                logger.warn("Reunion not found or access denied for id: {}", id);
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Vous n'avez pas accès à cette réunion ou elle n'existe pas");
            }
        } catch (Exception e) {
            logger.error("Error getting reunion: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Une erreur est survenue lors de la récupération de la réunion");
        }
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ReunionEntity>> getAllReunions() {
        return ResponseEntity.ok(reunionService.getAllReunions());
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateEtat(@PathVariable Long id, @RequestBody EtatDTO etatDto) {
        logger.debug("Updating reunion status for id: {} to status: {}", id, etatDto.getEtat());
        try {
            ReunionEntity reunion = reunionService.getReunionById(id);
            if (reunion == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Vous n'avez pas accès à cette réunion ou elle n'existe pas");
            }
            
            ReunionEntity updatedReunion = reunionService.updateReunionEtat(id, etatDto.getEtat());
            return ResponseEntity.ok(updatedReunion);
        } catch (IllegalStateException e) {
            logger.warn("Invalid state transition: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error updating reunion status: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Une erreur est survenue lors de la mise à jour du statut");
        }
    }

    @GetMapping("/etat/{etat}")
    @PreAuthorize("isAuthenticated()")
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
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReunionEntity> getDerniereReunion() {
        ReunionEntity reunion = reunionService.getDerniereReunion();
        if (reunion != null) {
            return ResponseEntity.ok(reunion);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/upload-pv")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> uploadPv(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Le fichier est vide");
        }

        try {
            ReunionEntity updated = reunionService.uploadPvFile(id, file);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/{id}/pv-file")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> downloadPvFile(@PathVariable Long id) {
        ReunionEntity reunion = reunionService.getReunionById(id);
        if (reunion == null || reunion.getPvFileData() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header("Content-Disposition", "inline; filename=\"" + reunion.getPvFileName() + "\"")
                .header("Content-Type", reunion.getPvFileType())
                .body(reunion.getPvFileData());
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReunionEntity> creerReunion(@RequestBody ReunionDto dto) {
        ReunionEntity saved = reunionService.creerReunionDepuisDto(dto);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/etat/a_venir")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Long> getUpcomingReunionsCount() {
        long count = reunionService.getUpcomingReunionsCount();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/upcoming")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ReunionEntity>> getUpcomingMeetings() {
        List<ReunionEntity> meetings = reunionService.findUpcomingMeetings();
        return ResponseEntity.ok(meetings);
    }
}

