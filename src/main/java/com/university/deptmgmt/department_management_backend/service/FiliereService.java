package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.model.Departement;
import com.university.deptmgmt.department_management_backend.model.activity;
import com.university.deptmgmt.department_management_backend.repository.ActivityRepository;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import com.university.deptmgmt.department_management_backend.repository.DepartementRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class FiliereService {
    private static final Logger logger = LoggerFactory.getLogger(FiliereService.class);

    private final FiliereRepository filiereRepository;
    private final ActivityRepository activityRepository;
    private final DepartementRepository departementRepository;

    @Autowired
    public FiliereService(FiliereRepository filiereRepository, ActivityRepository activityRepository, DepartementRepository departementRepository) {
        this.filiereRepository = filiereRepository;
        this.activityRepository = activityRepository;
        this.departementRepository = departementRepository;
    }

    @Transactional
    public FiliereEntity addFiliere(FiliereEntity filiere, User currentUser) {
        logger.debug("Adding filiere for user: {}", currentUser.getId());
        filiere.setUser(currentUser);
        return filiereRepository.save(filiere);
    }

    public Optional<FiliereEntity> getFiliereById(Long id, User currentUser) {
        logger.debug("Getting filiere {} for user: {}", id, currentUser.getId());
        Optional<FiliereEntity> filiere = filiereRepository.findById(id);
        
        if (filiere.isPresent()) {
            FiliereEntity f = filiere.get();
            // Si la filière n'a pas d'utilisateur associé ou si c'est l'utilisateur courant
            if (f.getUser() == null || f.getUser().getId().equals(currentUser.getId())) {
                return filiere;
            }
        }
        return Optional.empty();
    }

    public List<FiliereEntity> getAllFilieres(User currentUser) {
        logger.debug("Getting all filieres for user: {}", currentUser.getId());
        return filiereRepository.findByUser(currentUser);
    }

    @Transactional
    public FiliereEntity updateFiliere(Long id, FiliereEntity filiereDetails, User currentUser) {
        logger.debug("Updating filiere {} for user: {}", id, currentUser.getId());
        Optional<FiliereEntity> optionalFiliere = filiereRepository.findById(id);
        
        if (optionalFiliere.isPresent()) {
            FiliereEntity filiere = optionalFiliere.get();
            
            // Vérifier si l'utilisateur a le droit de modifier cette filière
            if (filiere.getUser() != null && !filiere.getUser().getId().equals(currentUser.getId())) {
                throw new IllegalStateException("Vous n'avez pas le droit de modifier cette filière");
            }

            // Mettre à jour les champs
            if (filiereDetails.getCode() != null) filiere.setCode(filiereDetails.getCode());
            if (filiereDetails.getNom() != null) filiere.setNom(filiereDetails.getNom());
            if (filiereDetails.getCycle() != null) filiere.setCycle(filiereDetails.getCycle());
            if (filiereDetails.getEtat() != null) filiere.setEtat(filiereDetails.getEtat());
            if (filiereDetails.getNombreSemestre() != null) filiere.setNombreSemestre(filiereDetails.getNombreSemestre());
            if (filiereDetails.getCapacite() != null) filiere.setCapacite(filiereDetails.getCapacite());
            if (filiereDetails.getNiveauAdmission() != null) filiere.setNiveauAdmission(filiereDetails.getNiveauAdmission());
            if (filiereDetails.getDateCreation() != null) filiere.setDateCreation(filiereDetails.getDateCreation());
            if (filiereDetails.getResponsable() != null) filiere.setResponsable(filiereDetails.getResponsable());
            if (filiereDetails.getDepartement() != null) filiere.setDepartement(filiereDetails.getDepartement());
            if (filiereDetails.getDescription() != null) filiere.setDescription(filiereDetails.getDescription());

            return filiereRepository.save(filiere);
        }
        throw new IllegalStateException("Filière non trouvée");
    }

    @Transactional
    public void deleteFiliere(Long id, User currentUser) {
        logger.debug("Deleting filiere {} for user: {}", id, currentUser.getId());
        Optional<FiliereEntity> filiere = filiereRepository.findById(id);
        
        if (filiere.isPresent()) {
            FiliereEntity f = filiere.get();
            // Vérifier si l'utilisateur a le droit de supprimer cette filière
            if (f.getUser() != null && !f.getUser().getId().equals(currentUser.getId())) {
                throw new IllegalStateException("Vous n'avez pas le droit de supprimer cette filière");
            }
            filiereRepository.deleteById(id);
        } else {
            throw new IllegalStateException("Filière non trouvée");
        }
    }

    public long getFiliereCount() {
        return filiereRepository.count();
    }

    //EXCEL:

    public void saveFromExcel(MultipartFile file) throws Exception {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            List<FiliereEntity> filieres = new ArrayList<>();

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // skip header row

                FiliereEntity f = new FiliereEntity();

                f.setNom(row.getCell(0).getStringCellValue());

                // capacite (Integer)
                if(row.getCell(1) != null) {
                    f.setCapacite((int)row.getCell(1).getNumericCellValue());
                }

                f.setCode(row.getCell(2).getStringCellValue());
                f.setCycle(row.getCell(3).getStringCellValue());

                // dateCreation (LocalDate) - assuming yyyy-MM-dd formatted String in Excel
                if(row.getCell(4) != null) {
                    String dateStr = row.getCell(4).getStringCellValue();
                    f.setDateCreation(LocalDate.parse(dateStr).atStartOfDay());
                }

                // Gérer le département
                String departementNom = row.getCell(5).getStringCellValue();
                Departement departement = departementRepository.findByName(departementNom)
                    .orElseThrow(() -> new IllegalArgumentException("Département non trouvé: " + departementNom));
                f.setDepartement(departement);

                if(row.getCell(6) != null) {
                    f.setDescription(row.getCell(6).getStringCellValue());
                }

                if(row.getCell(7) != null) {
                    f.setEtat(row.getCell(7).getStringCellValue());
                }

                if(row.getCell(8) != null) {
                    f.setNiveauAdmission(row.getCell(8).getStringCellValue());
                }

                if(row.getCell(9) != null) {
                    f.setNombreSemestre((int)row.getCell(9).getNumericCellValue());
                }

                if(row.getCell(10) != null) {
                    f.setResponsable(row.getCell(10).getStringCellValue());
                }

                filieres.add(f);
            }


            filiereRepository.saveAll(filieres);
        }
    }

    public List<FiliereEntity> importFilieres(List<FiliereEntity> filieres) {
        List<FiliereEntity> savedFilieres = new ArrayList<>();

        for (FiliereEntity filiere : filieres) {
            // Validation des données
            if (filiere.getNom() == null || filiere.getNom().trim().isEmpty()) {
                throw new IllegalArgumentException("Le nom de la filière est obligatoire");
            }

            // Vérifier si la filière existe déjà
            Optional<FiliereEntity> existingFiliere = filiereRepository.findByNom(filiere.getNom());
            if (existingFiliere.isPresent()) {
                // Mise à jour de la filière existante
                FiliereEntity existing = existingFiliere.get();
                existing.setCycle(filiere.getCycle());
                existing.setEtat(filiere.getEtat());
                existing.setNombreSemestre(filiere.getNombreSemestre());
                existing.setCapacite(filiere.getCapacite());
                existing.setNiveauAdmission(filiere.getNiveauAdmission());
                existing.setDateCreation(filiere.getDateCreation());
                existing.setResponsable(filiere.getResponsable());
                existing.setDepartement(filiere.getDepartement());
                existing.setDescription(filiere.getDescription());
                savedFilieres.add(filiereRepository.save(existing));
            } else {
                // Création d'une nouvelle filière
                savedFilieres.add(filiereRepository.save(filiere));
            }
        }

        return savedFilieres;
    }
}
