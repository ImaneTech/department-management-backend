//package com.university.deptmgmt.department_management_backend.service;
//
//
//import com.university.deptmgmt.department_management_backend.dto.BilanResultDto;
//import com.university.deptmgmt.department_management_backend.model.Bilan;
//import com.university.deptmgmt.department_management_backend.model.BilanAdmin;
//import com.university.deptmgmt.department_management_backend.model.BilanAdmin.HeuresParcours;
//import com.university.deptmgmt.department_management_backend.repository.DepartementRepository;
//import com.university.deptmgmt.department_management_backend.repository.EnseignantRepository;
//import com.university.deptmgmt.department_management_backend.repository.BilanRepository;
//
//import com.university.deptmgmt.department_management_backend.repository.UserRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//import java.util.*;
//
//@Service
//public class BilanCharge {
//
//
//    private final BilanRepository bilanRepository;
//
//    @Autowired
//    public BilanCharge(BilanRepository bilanRepository ) {
//        this.bilanRepository = bilanRepository;
//    }
//    public List<Bilan> genererRapportGlobal(String annee) {
//
//
//
//        List<BilanResultDto> resultats = bilanRepository.getBilanGlobalParEnseignant(annee);
//
//        Map<Long, Bilan> mapBilans = new HashMap<>();
//
//        for (BilanResultDto dto : resultats) {
//            Long id = dto.getEnseignantId();
//            Bilan bilan = mapBilans.computeIfAbsent(id, key -> {
//                Bilan b = new Bilan();
//                b.setEnseignantId(key);
//                b.setEnseignantNom(dto.getEnseignantNom());
//                b.setHeuresParcoursFiliere(new HashMap<>());
//                return b;
//            });
//
//            Bilan.HeuresDetail detail = new Bilan.HeuresDetail();
//            detail.setHeuresCours(dto.getHeuresCours());
//            detail.setHeuresTd(dto.getHeuresTd());
//            detail.setHeuresTp(dto.getHeuresTp());
//            detail.setHeuresSortie(dto.getHeuresSortie());
//            detail.setHeuresPfe(dto.getHeuresPfe());
//            detail.setSousTotal(dto.getSousTotal());
//
//            bilan.getHeuresParcoursFiliere().put(dto.getCle(), detail);
//            bilan.setTotalHeures(bilan.getTotalHeures() + dto.getSousTotal());
//        }
//
//        return new ArrayList<>(mapBilans.values());
//    }
//}