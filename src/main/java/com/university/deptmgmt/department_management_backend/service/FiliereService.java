package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.FiliereEntity;
import com.university.deptmgmt.department_management_backend.repository.FiliereRepository;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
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

    //Get All
    public List<FiliereEntity> getAllFilieres() {
        return filiereRepository.findAll();
    }
     //
    public FiliereEntity addFiliere(FiliereEntity filiere) {
        return filiereRepository.save(filiere);
    }

    public Optional<FiliereEntity> getFiliereById(Long id) {
        return filiereRepository.findById(id);
    }

   /* public Filiere getFiliereById(Long id) {
        return filiereRepository.findById(id).orElse(null);
    }*/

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

}
