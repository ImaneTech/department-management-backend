package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.PV;
import com.university.deptmgmt.department_management_backend.service.PVService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;


import com.university.deptmgmt.department_management_backend.service.PVService;
import com.university.deptmgmt.department_management_backend.model.PV;
import com.itextpdf.text.DocumentException;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Optional;

@RestController
@RequestMapping("/pv")

public class PVController {
    @Autowired
    private PVService pvService;
    @PostMapping
    public PV createPV(@RequestBody Map<String, Object> requestBody) {
        // Extraction du JSON manuellement (car personnesPresentes et Absentes sont juste des IDs)
        PV pv = new PV();
        pv.setSujet((String) requestBody.get("sujet"));
        pv.setDate(java.time.LocalDate.parse((String) requestBody.get("date")));
        pv.setHeure(java.time.LocalTime.parse((String) requestBody.get("heure")));
        pv.setLieu((String) requestBody.get("lieu"));
        pv.setOrdreDuJour((String) requestBody.get("ordreDuJour"));
        pv.setDecisions((String) requestBody.get("decisions"));
        pv.setRemarques((String) requestBody.get("remarques"));

        if (requestBody.get("dateProchaine") != null && !((String) requestBody.get("dateProchaine")).isEmpty()) {
            pv.setDateProchaine(java.time.LocalDate.parse((String) requestBody.get("dateProchaine")));
        }

        // Cast vers List<Long> depuis Object (car JSON ne connaît pas les types Java)
        List<Integer> presentIdsRaw = (List<Integer>) requestBody.get("personnesPresentes");
        List<Integer> absentIdsRaw = (List<Integer>) requestBody.get("personnesAbsentes");

        List<Long> presentIds = presentIdsRaw.stream().map(Integer::longValue).toList();
        List<Long> absentIds = absentIdsRaw.stream().map(Integer::longValue).toList();

        return pvService.savePV(pv, presentIds, absentIds);
    }


    // Télécharger le fichier PDF
    @GetMapping("/pdf/{id}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) throws DocumentException, IOException {
        Optional<PV> pv = pvService.getPVById(id);
        if (pv.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Appeler la méthode du service pour générer le PDF
        try {
            byte[] pdfBytes = pvService.generatePdf(pv.get());


            // Retourner le PDF avec les bons headers pour le téléchargement
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition", "attachment; filename=proces_verbal.pdf");
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            e.printStackTrace(); // 👈 Ajoute ça si ce n’est pas déjà fait
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur lors de la génération du fichier PDF.".getBytes());
        }
    }

        // Télécharger le fichier Word
        @GetMapping("/word/{id}")
        public ResponseEntity<byte[]> downloadWord (@PathVariable Long id) throws IOException {
            Optional<PV> pv = pvService.getPVById(id);
            if (pv.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            // Appeler la méthode du service pour générer le Word
            try {
                byte[] wordBytes = pvService.generateWord(pv.get());

                // Retourner le fichier Word avec les bons headers pour le téléchargement
                HttpHeaders headers = new HttpHeaders();
                headers.add("Content-Disposition", "attachment; filename=proces_verbal.docx");
                return ResponseEntity.ok()
                        .headers(headers)
                        .body(wordBytes);
            } catch (Exception e) {
                e.printStackTrace(); // 👈 Ajoute ça si ce n’est pas déjà fait
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erreur lors de la génération du fichier PDF.".getBytes());
            }

        }

}
