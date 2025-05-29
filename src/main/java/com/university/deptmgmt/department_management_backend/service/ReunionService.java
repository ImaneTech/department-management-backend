package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.ReunionEntity;
import com.university.deptmgmt.department_management_backend.model.etat;
import com.university.deptmgmt.department_management_backend.repository.EnseignantRepository;
import com.university.deptmgmt.department_management_backend.repository.ReunionRepository;
import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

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


}
