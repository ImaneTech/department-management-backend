package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.EnseignentEntity;
import com.university.deptmgmt.department_management_backend.repository.EnseignentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnseignentService {


    @Autowired
    private EnseignentRepository enseignentRepository;

    public EnseignentEntity addEnseignent(EnseignentEntity enseignent) {
        if (enseignent.getNom() == null || enseignent.getEmail() == null) {
            throw new IllegalArgumentException("Nom et Email sont obligatoires.");
        }
        return enseignentRepository.save(enseignent);
    }

    public List<EnseignentEntity> getAllEnseignents() {
        return enseignentRepository.findAll();
    }

    // Suppression par ID
    public void deleteEnseignent(Long id) {
        if (!enseignentRepository.existsById(id)) {
            throw new IllegalArgumentException("Aucun enseignant trouvé avec l'ID : " + id);
        }
        enseignentRepository.deleteById(id);
    }




}
