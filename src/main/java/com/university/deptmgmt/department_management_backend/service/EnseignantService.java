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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EnseignantService {
    private static final Logger logger = LoggerFactory.getLogger(EnseignantService.class);
    private final EnseignantRepository enseignantRepository;

    public EnseignantService(EnseignantRepository enseignantRepository) {
        this.enseignantRepository = enseignantRepository;
    }

    @Autowired
    private ActivityRepository activityRepository;

    @Transactional
    public EnseignantEntity addEnseignant(EnseignantEntity enseignant, User user) {
        logger.info("Adding new enseignant: {} {} for user: {}", 
                   enseignant.getPrenom(), enseignant.getNom(), user.getEmail());
        enseignant.setUser(user);
        return enseignantRepository.save(enseignant);
    }

    public List<EnseignantEntity> getAllEnseignants(User user) {
        logger.info("Getting all enseignants for user: {}", user.getEmail());
        return enseignantRepository.findByUser(user);
    }

    public EnseignantEntity getEnseignantById(Long id, User user) {
        logger.info("Getting enseignant with id: {} for user: {}", id, user.getEmail());
        return enseignantRepository.findById(id)
                .filter(enseignant -> enseignant.getUser().equals(user))
                .orElseThrow(() -> new RuntimeException("Enseignant not found or access denied"));
    }

    @Transactional
    public EnseignantEntity updateEnseignant(Long id, EnseignantEntity enseignantDetails, User user) {
        logger.info("Updating enseignant with id: {} for user: {}", id, user.getEmail());
        EnseignantEntity enseignant = getEnseignantById(id, user);
        enseignant.setNom(enseignantDetails.getNom());
        enseignant.setPrenom(enseignantDetails.getPrenom());
        enseignant.setEmail(enseignantDetails.getEmail());
        enseignant.setTelephone(enseignantDetails.getTelephone());
        enseignant.setDateNaissance(enseignantDetails.getDateNaissance());
        enseignant.setAdresse(enseignantDetails.getAdresse());
        enseignant.setSexe(enseignantDetails.getSexe());
        enseignant.setStatus(enseignantDetails.getStatus());
        return enseignantRepository.save(enseignant);
    }

    @Transactional
    public void deleteEnseignant(Long id, User user) {
        logger.info("Deleting enseignant with id: {} for user: {}", id, user.getEmail());
        EnseignantEntity enseignant = getEnseignantById(id, user);
        enseignantRepository.delete(enseignant);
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
