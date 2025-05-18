package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FiliereService {

    @Autowired
    private FiliereRepository filiereRepository;

    //Get All
    public List<FiliereEntity> getAllFilieres() {
        return filiereRepository.findAll();
    }
     //
    public FiliereEntity addFiliere(FiliereEntity filiere) {
        return filiereRepository.save(filiere);
    }

    public Optional<FiliereEntity> getFiliereById(Long id) {
        return filiereRepository.findById(id);
    }

    public FiliereEntity updateFiliere(Long id, FiliereEntity filiereDetails) {
        return filiereRepository.findById(id).map(filiere -> {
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
            return filiereRepository.save(filiere);
        }).orElseThrow(() -> new RuntimeException("Filière not found with ID: " + id));
    }

    public void deleteFiliere(Long id) {
        if (!filiereRepository.existsById(id)) {
            throw new RuntimeException("Filière not found with ID: " + id);
        }
        filiereRepository.deleteById(id);
    }
}
