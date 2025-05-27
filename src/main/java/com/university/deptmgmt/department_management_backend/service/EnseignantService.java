package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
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
import java.util.ArrayList;
import java.util.List;

@Service

public class EnseignantService {


    @Autowired
    private final EnseignantRepository enseignantRepository;

    public EnseignantService(EnseignantRepository enseignantRepository) {
        this.enseignantRepository = enseignantRepository;
    }

    public EnseignantEntity addEnseignent(EnseignantEntity enseignent) {
        if (enseignent.getNom() == null || enseignent.getEmail() == null) {
            throw new IllegalArgumentException("Nom et Email sont obligatoires.");
        }
        return enseignantRepository.save(enseignent);
    }

    public List<EnseignantEntity> getAllEnseignents() {
        return enseignantRepository.findAll();
    }

    // Suppression par ID
    public void deleteEnseignent(Long id) {
        if (!enseignantRepository.existsById(id)) {
            throw new IllegalArgumentException("Aucun enseignant trouvé avec l'ID : " + id);
        }
        enseignantRepository.deleteById(id);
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


}
