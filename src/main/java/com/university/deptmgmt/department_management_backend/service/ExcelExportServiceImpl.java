package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.dto.BilanAdminDto;
import com.university.deptmgmt.department_management_backend.dto.BilanResultDto;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.repository.BilanAdminRepository;
import com.university.deptmgmt.department_management_backend.repository.BilanRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.util.*;
import java.io.IOException;
import java.io.OutputStream;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExcelExportServiceImpl implements ExcelExportService {

    private final BilanRepository bilanRepository;
    private final BilanAdminRepository bilanAdminRepository;

    @Override
    public void exportBilanGlobal(OutputStream outputStream, User currentUser, int currentYear, int previousYear) throws IOException {
        List<BilanResultDto> bilanResults = bilanRepository.getBilanGlobalByDepartmentAndYears(
            currentUser.getDepartement().getId(),
            currentYear,
            previousYear
        );

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Bilan Global");

        // === En-tête ===
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Département: " + currentUser.getDepartement().getName());
        headerRow.createCell(1).setCellValue("Année académique: " + previousYear + "-" + currentYear);

        // === Préparer la structure dynamique pour calculer la largeur totale ===
        Set<String> cles = bilanResults.stream()
                .filter(d -> d.getHeuresCours() != null || d.getHeuresTd() != null ||
                        d.getHeuresTp() != null || d.getHeuresSortie() != null)
                .map(BilanResultDto::getCle)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        Set<String> enseignants = bilanResults.stream()
                .map(BilanResultDto::getEnseignantNom)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // === Créer les en-têtes de colonnes ===
        Row columnHeaderRow = sheet.createRow(1);
        columnHeaderRow.createCell(0).setCellValue("Enseignant");
        int colIndex = 1;
        for (String cle : cles) {
            columnHeaderRow.createCell(colIndex++).setCellValue(cle);
        }
        columnHeaderRow.createCell(colIndex).setCellValue("Total");

        // === Remplir les données ===
        int rowIndex = 2;
        for (String enseignant : enseignants) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(enseignant);

            // Filtrer les données pour cet enseignant
            Map<String, BilanResultDto> byCle = bilanResults.stream()
                    .filter(d -> d.getEnseignantNom().equals(enseignant))
                    .collect(Collectors.toMap(BilanResultDto::getCle, Function.identity()));

            double total = 0;
            colIndex = 1;
            for (String cle : cles) {
                BilanResultDto data = byCle.get(cle);
                if (data != null) {
                    double sousTotal = data.getSousTotal() != null ? data.getSousTotal() : 0;
                    row.createCell(colIndex).setCellValue(sousTotal);
                    total += sousTotal;
                }
                colIndex++;
            }
            row.createCell(colIndex).setCellValue(total);
        }

        // === Ajuster la largeur des colonnes ===
        for (int i = 0; i <= cles.size() + 1; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(outputStream);
        workbook.close();
    }

    @Override
    public void exportBilanAdmin(OutputStream outputStream, User currentUser, int currentYear, int previousYear) throws IOException {
        List<BilanAdminDto> bilanResults = bilanAdminRepository.getBilanAdminByDepartmentAndYears(
            currentUser.getDepartement().getId(),
            currentYear,
            previousYear
        );

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Bilan Admin");

        // === En-tête ===
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("Département: " + currentUser.getDepartement().getName());
        headerRow.createCell(1).setCellValue("Année académique: " + previousYear + "-" + currentYear);

        // === En-têtes de colonnes ===
        Row columnHeaderRow = sheet.createRow(1);
        columnHeaderRow.createCell(0).setCellValue("Enseignant");
        columnHeaderRow.createCell(1).setCellValue("Semestre");
        columnHeaderRow.createCell(2).setCellValue("Programme");
        columnHeaderRow.createCell(3).setCellValue("Total Heures");

        // === Remplir les données ===
        int rowIndex = 2;
        for (BilanAdminDto data : bilanResults) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(data.getNomEnseignant());
            row.createCell(1).setCellValue(data.getSemestre());
            row.createCell(2).setCellValue(data.getProgrammeFiliere());
            row.createCell(3).setCellValue(data.getTotalHeures() != null ? data.getTotalHeures() : 0);
        }

        // === Ajuster la largeur des colonnes ===
        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }

        workbook.write(outputStream);
        workbook.close();
    }
}