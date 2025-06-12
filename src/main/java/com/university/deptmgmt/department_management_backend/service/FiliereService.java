package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.model.activity;
import com.university.deptmgmt.department_management_backend.repository.ActivityRepository;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class FiliereService {



    public FiliereService(FiliereRepository filiereRepository) {
        this.filiereRepository = filiereRepository;
    }


    @Autowired
    private FiliereRepository filiereRepository;

    @Autowired
    private ActivityRepository activityRepository;



    //Get All
    public List<FiliereEntity> getAllFilieres() {
        return filiereRepository.findAll();
    }
     //
     // Ajout d'une filière + création de l'activité associée
     public FiliereEntity addFiliere(FiliereEntity filiere, User currentUser) {
         // Sauvegarder la filière
         FiliereEntity savedFiliere = filiereRepository.save(filiere);

         // Créer et sauvegarder l'activité
         activity newActivity = new activity();
         newActivity.setDescription("Nouvelle filière ajoutée : " + filiere.getNom());
         newActivity.setTime(LocalDateTime.now());
         newActivity.setUser(currentUser);
         newActivity.setDepartment(currentUser.getDepartement());
         activityRepository.save(newActivity);

         return savedFiliere;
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
                    f.setDateCreation(LocalDate.parse(dateStr));
                }

                f.setDepartement(row.getCell(5).getStringCellValue());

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
    public long getFiliereCount() {
        return filiereRepository.count();
    }




}
