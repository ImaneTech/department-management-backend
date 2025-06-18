package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.model.activity;
import com.university.deptmgmt.department_management_backend.repository.ActivityRepository;
import com.university.deptmgmt.department_management_backend.repository.EnseignantRepository;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service

public class EnseignantService {


    @Autowired
    private final EnseignantRepository enseignantRepository;

    public EnseignantService(EnseignantRepository enseignantRepository) {
        this.enseignantRepository = enseignantRepository;
    }

    @Autowired
    private ActivityRepository activityRepository;

    public EnseignantEntity addEnseignant(EnseignantEntity enseignant, User currentUser) {
        if (enseignant.getNom() == null || enseignant.getEmail() == null) {
            throw new IllegalArgumentException("Nom et Email sont obligatoires.");
        }

        EnseignantEntity savedEnseignant = enseignantRepository.save(enseignant);

        // Créer et sauvegarder l'activité
        activity newActivity = new activity();
        newActivity.setDescription("Nouvel enseignant ajouté : " + enseignant.getNom());
        newActivity.setTime(LocalDateTime.now());
        newActivity.setUser(currentUser);
        newActivity.setDepartment(currentUser.getDepartement());
        activityRepository.save(newActivity);

        return savedEnseignant;
    }
    public Optional<EnseignantEntity> getEnseignantById(Long id) {
        return enseignantRepository.findById(id);
    }


    public List<EnseignantEntity> getAllEnseignants() {
        return enseignantRepository.findAll();
    }

    // Suppression par ID
    public void deleteEnseignent(Long id) {
        if (!enseignantRepository.existsById(id)) {
            throw new IllegalArgumentException("Aucun enseignant trouvé avec l'ID : " + id);
        }
        enseignantRepository.deleteById(id);
    }



    public EnseignantEntity updateEnseignant(Long id, EnseignantEntity enseignantDetails) {
        EnseignantEntity existing = enseignantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Enseignant non trouvé avec id " + id));

        if (enseignantDetails.getNom() != null) existing.setNom(enseignantDetails.getNom());
        if (enseignantDetails.getPrenom() != null) existing.setPrenom(enseignantDetails.getPrenom());
        if (enseignantDetails.getTelephone() != null) existing.setTelephone(enseignantDetails.getTelephone());
        if (enseignantDetails.getEmail() != null) existing.setEmail(enseignantDetails.getEmail());
        if (enseignantDetails.getDateNaissance() != null) existing.setDateNaissance(enseignantDetails.getDateNaissance());
        if (enseignantDetails.getAdresse() != null) existing.setAdresse(enseignantDetails.getAdresse());
        if (enseignantDetails.getSexe() != null) existing.setSexe(enseignantDetails.getSexe());
        if (enseignantDetails.getStatus() != null) existing.setStatus(enseignantDetails.getStatus());

        return enseignantRepository.save(existing);
    }

    public void saveFromExcel(MultipartFile file) throws Exception {
        List<EnseignantEntity> enseignants = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // skip header

                EnseignantEntity enseignant = new EnseignantEntity();

//                // Assume columns: fullName (0), email (1)
//                Cell fullNameCell = row.getCell(0);
//                Cell emailCell = row.getCell(1);
//
//                if (fullNameCell != null) {
//                    enseignant.setFullName(fullNameCell.getStringCellValue());
//                }
//                if (emailCell != null) {
//                    enseignant.setEmail(emailCell.getStringCellValue());
//                }

                enseignants.add(enseignant);
            }
        }
        enseignantRepository.saveAll(enseignants);
    }

    public List<EnseignantEntity> importEnseignants(List<EnseignantEntity> enseignants) {
        List<EnseignantEntity> savedEnseignants = new ArrayList<>();

        for (EnseignantEntity enseignant : enseignants) {
            // Validation
            if (enseignant.getNom() == null || enseignant.getNom().trim().isEmpty()) {
                throw new IllegalArgumentException("Le nom de l'enseignant est obligatoire");
            }
            if (enseignant.getEmail() == null || enseignant.getEmail().trim().isEmpty()) {
                throw new IllegalArgumentException("L'email de l'enseignant est obligatoire");
            }


            Optional<EnseignantEntity> existingEnseignant = enseignantRepository
                    .findByEmail(enseignant.getEmail());

            if (existingEnseignant.isPresent()) {
                // Update existing teacher
                EnseignantEntity existing = existingEnseignant.get();
                existing.setNom(enseignant.getNom());
                existing.setPrenom(enseignant.getPrenom());
                existing.setTelephone(enseignant.getTelephone());
                existing.setDateNaissance(enseignant.getDateNaissance());
                existing.setAdresse(enseignant.getAdresse());
                existing.setSexe(enseignant.getSexe());
                existing.setStatus(enseignant.getStatus());
                savedEnseignants.add(enseignantRepository.save(existing));
            } else {

                savedEnseignants.add(enseignantRepository.save(enseignant));
            }
        }

        return savedEnseignants;
    }
    public long getEnseignantCount() {
        return enseignantRepository.count();
    }
}
