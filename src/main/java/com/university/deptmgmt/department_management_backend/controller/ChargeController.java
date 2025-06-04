package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.Charge;
import com.university.deptmgmt.department_management_backend.service.ChargeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/charges")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class ChargeController {

    private final ChargeService chargeService;

    // ✅ Enregistrer une liste de charges
    @PostMapping
    public List<Charge> saveCharges(@RequestBody List<Charge> charges) {
        return chargeService.saveAllCharges(charges);
    }

    // ✅ Récupérer toutes les charges
    @GetMapping
    public List<Charge> getAllCharges() {
        return chargeService.getAllCharges();
    }

    // ✅ Récupérer les charges par enseignant
    @GetMapping("/enseignant/{enseignantId}")
    public List<Charge> getChargesByEnseignant(@PathVariable Long enseignantId) {
        return chargeService.getChargesByEnseignant(enseignantId);
    }

    // ✅ Récupérer les charges par coordinateur
    @GetMapping("/coordinateur/{coordinateurId}")
    public List<Charge> getChargesByCoordinateur(@PathVariable Long coordinateurId) {
        return chargeService.getChargesByCoordinateur(coordinateurId);
    }
    // Endpoints existants...

    // Récupérer une charge par ID
    @GetMapping("/{id}")
    public Charge getChargeById(@PathVariable Long id) {
        return chargeService.getChargeById(id);
    }

    // Mettre à jour une charge
    @PutMapping("/{id}")
    public Charge updateCharge(@PathVariable Long id, @RequestBody Charge charge) {
        return chargeService.updateCharge(id, charge);
    }

    // Supprimer une charge
    @DeleteMapping("/{id}")
    public void deleteCharge(@PathVariable Long id) {
        chargeService.deleteCharge(id);
    }

    // Récupérer les charges par filière
    @GetMapping("/filiere/{filiereId}")
    public List<Charge> getChargesByFiliere(@PathVariable Long filiereId) {
        return chargeService.getChargesByFiliere(filiereId);
    }

    // Récupérer les charges par module
    @GetMapping("/module/{moduleId}")
    public List<Charge> getChargesByModule(@PathVariable Long idModule) {
        return chargeService.getChargesByModule(idModule);
    }

    // Récupérer les charges par session et semestre
    @GetMapping("/session/{session}/semestre/{semestre}")
    public List<Charge> getChargesBySessionAndSemestre(
            @PathVariable String session,
            @PathVariable String semestre) {
        return chargeService.getChargesBySessionAndSemestre(session, semestre);
    }

    // Calculer le total des heures par enseignant
    @GetMapping("/total-heures/enseignant/{enseignantId}")
    public Map<String, Integer> getTotalHeuresByEnseignant(@PathVariable Long enseignantId) {
        return chargeService.calculateTotalHeuresByEnseignant(enseignantId);
    }
}