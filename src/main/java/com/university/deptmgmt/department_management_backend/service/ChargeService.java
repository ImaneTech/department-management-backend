package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.Charge;
import com.university.deptmgmt.department_management_backend.repository.ChargeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChargeService {

    private final ChargeRepository chargeRepository;

    public List<Charge> saveAllCharges(List<Charge> charges) {
        return chargeRepository.saveAll(charges);
    }

    public List<Charge> getAllCharges() {
        return chargeRepository.findAll();
    }

    public List<Charge> getChargesByEnseignant(Long enseignantId) {
        return chargeRepository.findByEnseignantId(enseignantId);
    }

    public List<Charge> getChargesByCoordinateur(Long coordinateurId) {
        return chargeRepository.findByCoordinateurId(coordinateurId);
    }
}