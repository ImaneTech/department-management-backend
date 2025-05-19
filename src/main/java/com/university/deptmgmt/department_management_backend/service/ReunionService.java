package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.EnseignentEntity;
import com.university.deptmgmt.department_management_backend.model.ReunionEntity;
import com.university.deptmgmt.department_management_backend.model.etat;
import com.university.deptmgmt.department_management_backend.repository.EnseignentRepository;
import com.university.deptmgmt.department_management_backend.repository.ReunionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReunionService {

    private final ReunionRepository reunionRepository;
    private final EnseignentRepository enseignentRepository;

    public ReunionService(ReunionRepository reunionRepository, EnseignentRepository enseignentRepository) {
        this.reunionRepository = reunionRepository;
        this.enseignentRepository = enseignentRepository;
    }

    public ReunionEntity creerReunion(ReunionEntity reunion) {
        if (reunion.getEnseignants() != null && !reunion.getEnseignants().isEmpty()) {
            List<Long> ids = reunion.getEnseignants().stream()
                    .map(EnseignentEntity::getIdEnseignent)
                    .collect(Collectors.toList());

            List<EnseignentEntity> enseignants = enseignentRepository.findAllById(ids);
            reunion.setEnseignants(enseignants);
        }

        ReunionEntity saved = reunionRepository.save(reunion);

        if (reunion.isEnvoyerEmail()) {
            // TODO: Ajouter la logique d'envoi d'e-mails ici
        }

        return saved;
    }

    public List<EnseignentEntity> getAllEnseignants() {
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



}
