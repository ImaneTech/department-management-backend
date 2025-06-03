package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.Charge;
import com.university.deptmgmt.department_management_backend.service.ChargeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
}