package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.model.PV;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.service.PVService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/pvs")
@CrossOrigin(origins = "http://localhost:3000")
public class PVController {
    private static final Logger logger = LoggerFactory.getLogger(PVController.class);
    private final PVService pvService;

    public PVController(PVService pvService) {
        this.pvService = pvService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PV> createPV(@RequestBody PV pv,
                                     @AuthenticationPrincipal User user) {
        logger.info("Creating new PV for user: {}", user.getEmail());
        return ResponseEntity.ok(pvService.addPV(pv, user));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<PV>> getAllPVs(@AuthenticationPrincipal User user) {
        logger.info("Getting all PVs for user: {}", user.getEmail());
        return ResponseEntity.ok(pvService.getAllPVs(user));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PV> getPVById(@PathVariable Long id,
                                      @AuthenticationPrincipal User user) {
        logger.info("Getting PV with id: {} for user: {}", id, user.getEmail());
        return ResponseEntity.ok(pvService.getPVById(id, user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PV> updatePV(@PathVariable Long id,
                                     @RequestBody PV pvDetails,
                                     @AuthenticationPrincipal User user) {
        logger.info("Updating PV with id: {} for user: {}", id, user.getEmail());
        return ResponseEntity.ok(pvService.updatePV(id, pvDetails, user));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deletePV(@PathVariable Long id,
                                       @AuthenticationPrincipal User user) {
        logger.info("Deleting PV with id: {} for user: {}", id, user.getEmail());
        pvService.deletePV(id, user);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/word")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> generateWordDocument(@PathVariable Long id,
                                                     @AuthenticationPrincipal User user) throws IOException {
        logger.info("Generating Word document for PV with id: {} for user: {}", id, user.getEmail());
        PV pv = pvService.getPVById(id, user);
        byte[] document = pvService.generateWord(pv);
        
                HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "pv_" + id + ".docx");
        
                return ResponseEntity.ok()
                        .headers(headers)
                .body(document);
    }
}
