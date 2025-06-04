package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.Charge;
import com.university.deptmgmt.department_management_backend.repository.ChargeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

        public Charge getChargeById(Long id) {
            return chargeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Charge non trouvée"));
        }

        public Charge updateCharge(Long id, Charge charge) {
            Charge existingCharge = getChargeById(id);
            // Mettre à jour les champs
            existingCharge.setProgramme(charge.getProgramme());
            existingCharge.setSession(charge.getSession());
            existingCharge.setSemester(charge.getSemester());
            existingCharge.setFiliere(charge.getFiliere());
            existingCharge.setEnseignantId(charge.getEnseignantId());
            existingCharge.setNbrDeGroupeTd(charge.getNbrDeGroupeTd());
            existingCharge.setNbrDeGroupeTp(charge.getNbrDeGroupeTp());
            existingCharge.setNbrDeGroupeSortie(charge.getNbrDeGroupeSortie());
            existingCharge.setTotaleHeurTd(charge.getTotaleHeurTd());
            existingCharge.setTotaleHeurTp(charge.getTotaleHeurTp());
            existingCharge.setTotaleHeurSortie(charge.getTotaleHeurSortie());
            existingCharge.setTotaleHeurCm(charge.getTotaleHeurCm());
            existingCharge.setCoordinateurId(charge.getCoordinateurId());
            existingCharge.setTotalHeures(charge.getTotalHeures());
            existingCharge.setModule(charge.getModule());

            return chargeRepository.save(existingCharge);
        }

        public void deleteCharge(Long id) {
            chargeRepository.deleteById(id);
        }

        public List<Charge> getChargesByFiliere(Long filiereId) {
            return chargeRepository.findByFiliereId(filiereId);
        }

        public List<Charge> getChargesByModule(Long idModule) {
            return chargeRepository.findByModule_IdModule(idModule);
        }

        public List<Charge> getChargesBySessionAndSemestre(String session, String semestre) {
            return chargeRepository.findBySessionAndSemester(session, semestre);
        }

        public Map<String, Integer> calculateTotalHeuresByEnseignant(Long enseignantId) {
            List<Charge> charges = getChargesByEnseignant(enseignantId);
            Map<String, Integer> totalHeures = new HashMap<>();

            int totalCM = 0;
            int totalTD = 0;
            int totalTP = 0;
            int totalSortie = 0;

            for (Charge charge : charges) {
                totalCM += charge.getTotaleHeurCm();
                totalTD += charge.getTotaleHeurTd();
                totalTP += charge.getTotaleHeurTp();
                totalSortie += charge.getTotaleHeurSortie();
            }

            totalHeures.put("totalCM", totalCM);
            totalHeures.put("totalTD", totalTD);
            totalHeures.put("totalTP", totalTP);
            totalHeures.put("totalSortie", totalSortie);
            totalHeures.put("totalGeneral", totalCM + totalTD + totalTP + totalSortie);

            return totalHeures;
        }
    }