package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.ReunionEntity;
import com.university.deptmgmt.department_management_backend.model.etat;
import com.university.deptmgmt.department_management_backend.repository.EnseignantRepository;
import com.university.deptmgmt.department_management_backend.repository.ReunionRepository;
import jakarta.persistence.EntityNotFoundException;

import lombok.Value;
import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
import jakarta.transaction.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ReunionService {

    private final ReunionRepository reunionRepository;
    private final EnseignantRepository enseignentRepository;
    private final EmailService emailService;



    public ReunionService(ReunionRepository reunionRepository, EnseignantRepository enseignentRepository, EmailService emailService) {
        this.reunionRepository = reunionRepository;
        this.enseignentRepository = enseignentRepository;
        this.emailService = emailService;

    }

    public ReunionEntity creerReunion(ReunionEntity reunion) {
        if (reunion.getEnseignants() != null && !reunion.getEnseignants().isEmpty()) {
            List<Long> ids = reunion.getEnseignants().stream()
                    .map(EnseignantEntity::getIdEnseignent)
                    .collect(Collectors.toList());

            List<EnseignantEntity> enseignants = enseignentRepository.findAllById(ids);
            reunion.setEnseignants(enseignants);
        }

        ReunionEntity saved = reunionRepository.save(reunion);

        if (reunion.isEnvoyerEmail() && reunion.getEnseignants() != null) {
            String contenu = String.format(
                    "Bonjour,\n\nVous êtes invité à une réunion.\n\nSujet: %s\nDate: %s\nHeure: %s\nLieu: %s\nDescription: %s\n\nCordialement.",
                    reunion.getSujet(),
                    reunion.getDate(),
                    reunion.getHeure(),
                    reunion.getLieu(),
                    reunion.getDescription()
            );
            emailService.envoyerInvitation(reunion.getEnseignants(), "Invitation à une réunion", contenu);
        }

        return saved;
    }

    public List<EnseignantEntity> getAllEnseignants() {
        return enseignentRepository.findAll();
    }


    public List<ReunionEntity> getAllReunions() {return reunionRepository.findAll();
    }

    public ReunionEntity getReunionById(Long id) {
        return reunionRepository.findById(id).orElse(null);
    }


    public List<ReunionEntity> getReunionsByStatus(etat etat) {
        return reunionRepository.findByEtat(etat);
    }

    public ReunionEntity getDerniereReunion() {
        return reunionRepository.findTopByOrderByDateDescHeureDesc();
    }

  /*  // Ajoutez cette méthode
    public ReunionEntity updateReunionEtat(Long id, etat nouvelEtat) {
        ReunionEntity reunion = reunionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

        reunion.setEtat(nouvelEtat);
        return reunionRepository.save(reunion);
    }*/

    @Transactional
    public ReunionEntity updateReunionEtat(Long id, etat nouvelEtat) {
        ReunionEntity reunion = reunionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Réunion introuvable"));

        if (reunion.getEtat() == nouvelEtat) {
            throw new IllegalStateException("Le statut est déjà à " + nouvelEtat);
        }

        reunion.setEtat(nouvelEtat);
        return reunionRepository.save(reunion);  // @Transactional garantit la persistance
    }


/*

    @Transactional
    public ReunionEntity uploadPvFile(Long reunionId, MultipartFile file) {
        ReunionEntity reunion = reunionRepository.findById(reunionId)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

        try {
            String uploadDir = "uploads/pv";
            Files.createDirectories(Paths.get(uploadDir));

            String fileName = "pv_" + reunionId + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Pour accès via HTTP
            reunion.setPvFilePath("/uploads/pv/" + fileName);

            return reunionRepository.save(reunion);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'upload du PV : " + e.getMessage(), e);
        }
    }
*/


    @Transactional
    public ReunionEntity uploadPvFile(Long reunionId, MultipartFile file) {
        ReunionEntity reunion = reunionRepository.findById(reunionId)
                .orElseThrow(() -> new RuntimeException("Réunion non trouvée"));

        try {
            reunion.setPvFileData(file.getBytes());
            reunion.setPvFileName(file.getOriginalFilename());
            reunion.setPvFileType(file.getContentType());

            return reunionRepository.save(reunion);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la lecture du fichier : " + e.getMessage(), e);
        }
    }



}






