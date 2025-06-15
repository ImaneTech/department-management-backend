package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.dto.BilanAdminDto;
import com.university.deptmgmt.department_management_backend.dto.BilanResultDto;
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
    public void exportBilanGlobal(OutputStream outputStream) throws IOException {
        List<BilanResultDto> data = bilanRepository.getBilanGlobal();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Bilan Global");

        Font boldFont = workbook.createFont();
        boldFont.setBold(true);

        CellStyle titleStyle = workbook.createCellStyle();
        titleStyle.setFont(boldFont);
        titleStyle.setAlignment(HorizontalAlignment.CENTER);
        titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // Style pour bordures normales (remplace les bordures épaisses)
        CellStyle borderStyle = workbook.createCellStyle();
        borderStyle.setBorderTop(BorderStyle.THIN);
        borderStyle.setBorderBottom(BorderStyle.THIN);
        borderStyle.setBorderLeft(BorderStyle.THIN);
        borderStyle.setBorderRight(BorderStyle.THIN);
        borderStyle.setFont(boldFont);
        borderStyle.setAlignment(HorizontalAlignment.CENTER);
        borderStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // === Styles de couleur pour les parcours/filières (couleurs claires) ===
        List<CellStyle> parcoursStyles = new ArrayList<>();
        List<CellStyle> parcoursHeaderStyles = new ArrayList<>();
        List<IndexedColors> colors = Arrays.asList(
                IndexedColors.PALE_BLUE,
                IndexedColors.LIGHT_GREEN,
                IndexedColors.LIGHT_YELLOW,
                IndexedColors.ROSE,
                IndexedColors.LIGHT_TURQUOISE,
                IndexedColors.LAVENDER,
                IndexedColors.LIGHT_CORNFLOWER_BLUE,
                IndexedColors.TAN,
                IndexedColors.LIGHT_ORANGE,
                IndexedColors.LEMON_CHIFFON
        );

        // Style pour la colonne Total (jaune avec bordures normales et centrage)
        CellStyle totalStyle = workbook.createCellStyle();
        totalStyle.cloneStyleFrom(borderStyle);
        totalStyle.setFillForegroundColor(IndexedColors.YELLOW.getIndex());
        totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        totalStyle.setAlignment(HorizontalAlignment.CENTER);
        totalStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // Style pour les en-têtes de titre (bordures normales)
        CellStyle headerTitleStyle = workbook.createCellStyle();
        headerTitleStyle.setFont(boldFont);
        headerTitleStyle.setAlignment(HorizontalAlignment.CENTER);
        headerTitleStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerTitleStyle.setBorderTop(BorderStyle.THIN);
        headerTitleStyle.setBorderBottom(BorderStyle.THIN);
        headerTitleStyle.setBorderLeft(BorderStyle.THIN);
        headerTitleStyle.setBorderRight(BorderStyle.THIN);
        headerTitleStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        headerTitleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // ===== PARTIE 1 : HEADER TITLES =====
        // Style for header titles container with normal borders
        CellStyle headerContainerStyle = workbook.createCellStyle();
        headerContainerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerContainerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerContainerStyle.setWrapText(true);
        headerContainerStyle.setFont(boldFont);
        headerContainerStyle.setBorderTop(BorderStyle.THIN);
        headerContainerStyle.setBorderBottom(BorderStyle.THIN);
        headerContainerStyle.setBorderLeft(BorderStyle.THIN);
        headerContainerStyle.setBorderRight(BorderStyle.THIN);
        headerContainerStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        headerContainerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Marges : Top margin = 3 rows, Left margin = 2 columns
        int topMargin = 3;
        int leftMargin = 2;

        // === Préparer la structure dynamique pour calculer la largeur totale ===
        Set<String> cles = data.stream()
                .filter(d -> d.getHeuresCours() != null || d.getHeuresTd() != null ||
                        d.getHeuresTp() != null || d.getHeuresSortie() != null)
                .map(BilanResultDto::getCle)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        Set<String> enseignants = data.stream()
                .map(BilanResultDto::getEnseignantNom)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        List<String> sousColonnes = List.of("Cours", "TD", "TP", "Sortie", "Total");

        // Calculer la largeur totale du tableau principal
        int totalTableWidth = 1 + (cles.size() * 5); // 1 pour enseignant + 5 colonnes par parcours

        // Centrer les en-têtes par rapport au tableau principal
        int headerStartCol = leftMargin + (totalTableWidth - 6) / 2; // 6 est la largeur des headers
        if (headerStartCol < leftMargin) headerStartCol = leftMargin; // S'assurer qu'on ne va pas en négatif

        // Determine the container width (independent of main table)
        int containerWidth = 6; // Fixed width for headers
        int rowIdx = topMargin; // Commencer après la marge du haut

        // Create first row for title
        Row headerTitle = sheet.createRow(rowIdx++);
        headerTitle.setHeightInPoints(30);

        // Create merged region for title
        sheet.addMergedRegion(new CellRangeAddress(headerTitle.getRowNum(), headerTitle.getRowNum(),
                headerStartCol, headerStartCol + containerWidth - 1));
        Cell cellTitle = headerTitle.createCell(headerStartCol);
        cellTitle.setCellValue("Faculté des Sciences et Techniques");
        cellTitle.setCellStyle(headerContainerStyle);

        // Apply border style to all cells in the merged region
        for (int i = headerStartCol; i < headerStartCol + containerWidth; i++) {
            Cell borderCell = headerTitle.getCell(i);
            if (borderCell == null) {
                borderCell = headerTitle.createCell(i);
            }
            borderCell.setCellStyle(headerContainerStyle);
        }

        // Create second row for department charge
        Row headerDepartment = sheet.createRow(rowIdx++);
        headerDepartment.setHeightInPoints(25);

        // Create merged region for department charge
        sheet.addMergedRegion(new CellRangeAddress(headerDepartment.getRowNum(), headerDepartment.getRowNum(),
                headerStartCol, headerStartCol + containerWidth - 1));
        Cell cellDepartment = headerDepartment.createCell(headerStartCol);
        cellDepartment.setCellValue("Charge Horaire totale du Département");
        cellDepartment.setCellStyle(headerContainerStyle);

        // Apply border style to all cells in the merged region
        for (int i = headerStartCol; i < headerStartCol + containerWidth; i++) {
            Cell borderCell = headerDepartment.getCell(i);
            if (borderCell == null) {
                borderCell = headerDepartment.createCell(i);
            }
            borderCell.setCellStyle(headerContainerStyle);
        }

        // Create third row for year
        Row headerYear = sheet.createRow(rowIdx++);
        headerYear.setHeightInPoints(25);

        // Create merged region for year
        sheet.addMergedRegion(new CellRangeAddress(headerYear.getRowNum(), headerYear.getRowNum(),
                headerStartCol, headerStartCol + containerWidth - 1));
        Cell cellYear = headerYear.createCell(headerStartCol);
        cellYear.setCellValue("Année Universitaire : 2024-2025");
        cellYear.setCellStyle(headerContainerStyle);

        // Apply border style to all cells in the merged region
        for (int i = headerStartCol; i < headerStartCol + containerWidth; i++) {
            Cell borderCell = headerYear.getCell(i);
            if (borderCell == null) {
                borderCell = headerYear.createCell(i);
            }
            borderCell.setCellStyle(headerContainerStyle);
        }

        // Ligne vide pour séparer les titres du tableau principal
        Row emptyRow = sheet.createRow(rowIdx++);
        emptyRow.setHeightInPoints(sheet.getDefaultRowHeightInPoints() * 0.5f);

        int rowIndex = rowIdx + 1; // Commencer le tableau principal après les headers

        // === Créer les styles pour chaque parcours/filière avec bordures normales et centrage ===
        int colorIndex = 0;
        for (String cle : cles) {
            // Style pour les données
            CellStyle style = workbook.createCellStyle();
            style.cloneStyleFrom(borderStyle);
            style.setFillForegroundColor(colors.get(colorIndex % colors.size()).getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            parcoursStyles.add(style);

            // Style pour les headers de parcours/filière
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.cloneStyleFrom(borderStyle);
            headerStyle.setFillForegroundColor(colors.get(colorIndex % colors.size()).getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setFont(boldFont);
            parcoursHeaderStyles.add(headerStyle);

            colorIndex++;
        }

        // === 3. Header Ligne 1 : Enseignant + Programme/Filière fusionnés ===
        Row header1 = sheet.createRow(rowIndex++);
        header1.setHeightInPoints(sheet.getDefaultRowHeightInPoints() * 2); // doubler la hauteur
        Cell enseignantCell = header1.createCell(leftMargin); // Utiliser leftMargin au lieu de 0
        enseignantCell.setCellValue("Enseignant");
        enseignantCell.setCellStyle(borderStyle);
        sheet.addMergedRegion(new CellRangeAddress(rowIndex - 1, rowIndex, leftMargin, leftMargin)); // fusion verticale pour enseignant

        int colIndex = leftMargin + 1; // Commencer après la marge gauche
        int parcoursIndex = 0;
        for (String cle : cles) {
            Cell cell = header1.createCell(colIndex);
            cell.setCellValue(cle);
            cell.setCellStyle(parcoursHeaderStyles.get(parcoursIndex)); // Utiliser la couleur du parcours
            sheet.addMergedRegion(new CellRangeAddress(rowIndex - 1, rowIndex - 1, colIndex, colIndex + 4));

            // Appliquer le style à toutes les cellules fusionnées pour assurer la continuité des bordures
            for (int i = colIndex; i <= colIndex + 4; i++) {
                Cell mergedCell = header1.getCell(i);
                if (mergedCell == null) {
                    mergedCell = header1.createCell(i);
                }
                mergedCell.setCellStyle(parcoursHeaderStyles.get(parcoursIndex));
            }

            colIndex += 5;
            parcoursIndex++;
        }

        // === 4. Header Ligne 2 : Sous-colonnes (Cours, TD, ...) ===
        Row header2 = sheet.createRow(rowIndex++);
        header2.setHeightInPoints(sheet.getDefaultRowHeightInPoints() * 2); // doubler la hauteur

        // Créer et styler la cellule enseignant vide pour la ligne 2
        Cell enseignantCell2 = header2.createCell(leftMargin);
        enseignantCell2.setCellValue("");
        enseignantCell2.setCellStyle(borderStyle);

        colIndex = leftMargin + 1; // Commencer après la marge gauche
        parcoursIndex = 0;
        for (String cle : cles) {
            for (int subIndex = 0; subIndex < sousColonnes.size(); subIndex++) {
                Cell cell = header2.createCell(colIndex++);
                cell.setCellValue(sousColonnes.get(subIndex));
                // Appliquer la couleur jaune pour la colonne Total, sinon la couleur du parcours
                if (sousColonnes.get(subIndex).equals("Total")) {
                    CellStyle totalHeaderStyle = workbook.createCellStyle();
                    totalHeaderStyle.cloneStyleFrom(totalStyle);
                    totalHeaderStyle.setFont(boldFont);
                    cell.setCellStyle(totalHeaderStyle);
                } else {
                    CellStyle subHeaderStyle = workbook.createCellStyle();
                    subHeaderStyle.cloneStyleFrom(parcoursHeaderStyles.get(parcoursIndex));
                    cell.setCellStyle(subHeaderStyle);
                }
            }
            parcoursIndex++;
        }

        // === 5. Remplissage des données ===
        for (String enseignant : enseignants) {
            Row row = sheet.createRow(rowIndex++);
            row.setHeightInPoints(sheet.getDefaultRowHeightInPoints() * 2);
            Cell enseignantNameCell = row.createCell(leftMargin);
            enseignantNameCell.setCellValue(enseignant);
            enseignantNameCell.setCellStyle(borderStyle);

            // Filtrer les données pour cet enseignant
            Map<String, BilanResultDto> byCle = data.stream()
                    .filter(d -> d.getEnseignantNom().equals(enseignant))
                    .collect(Collectors.toMap(BilanResultDto::getCle, Function.identity()));

            colIndex = leftMargin + 1;
            parcoursIndex = 0;

            // Ne parcourir que les clés qui ont des données pour cet enseignant
            Set<String> clesAvecDonnees = byCle.keySet();

            for (String cle : cles) {
                BilanResultDto dto = byCle.get(cle);

                // Si pas de données pour cette clé, passer à la suivante
                if (dto == null) {
                    // Créer quand même les cellules vides avec le style approprié
                    for (int i = 0; i < 5; i++) { // 5 colonnes par clé
                        Cell emptyCell = row.createCell(colIndex++);
                        emptyCell.setCellValue(0);
                        if (i == 4) { // La dernière colonne est le Total
                            emptyCell.setCellStyle(totalStyle);
                        } else {
                            emptyCell.setCellStyle(parcoursStyles.get(parcoursIndex));
                        }
                    }
                    parcoursIndex++;
                    continue;
                }

                // Cours
                Cell coursCell = row.createCell(colIndex++);
                coursCell.setCellValue(safe(dto.getHeuresCours()));
                coursCell.setCellStyle(parcoursStyles.get(parcoursIndex));

                // TD
                Cell tdCell = row.createCell(colIndex++);
                tdCell.setCellValue(safe(dto.getHeuresTd()));
                tdCell.setCellStyle(parcoursStyles.get(parcoursIndex));

                // TP
                Cell tpCell = row.createCell(colIndex++);
                tpCell.setCellValue(safe(dto.getHeuresTp()));
                tpCell.setCellStyle(parcoursStyles.get(parcoursIndex));

                // Sortie
                Cell sortieCell = row.createCell(colIndex++);
                sortieCell.setCellValue(safe(dto.getHeuresSortie()));
                sortieCell.setCellStyle(parcoursStyles.get(parcoursIndex));

                // Total (en jaune)
                Cell totalCell = row.createCell(colIndex++);
                totalCell.setCellValue(safe(dto.getSousTotal()));
                totalCell.setCellStyle(totalStyle);

                parcoursIndex++;
            }
        }

        // === Doubler la largeur des colonnes du tableau principal uniquement ===
        int totalColumns = cles.size() * 5 + 1 + leftMargin; // +1 pour colonne Enseignant + leftMargin
        for (int i = leftMargin; i < totalColumns; i++) {
            int currentWidth = sheet.getColumnWidth(i);
            sheet.setColumnWidth(i, currentWidth * 2);
        }

        // === Ajuster la largeur des colonnes des headers indépendamment ===
        for (int i = headerStartCol; i < headerStartCol + containerWidth; i++) {
            sheet.setColumnWidth(i, 4000); // Largeur fixe pour les headers
        }

        workbook.write(outputStream);
        workbook.close();
    }

    private double safe(Double d) {
        return d != null ? d : 0;
    }

    @Override
    public void exportBilanAdmin(OutputStream outputStream) throws IOException {
        List<BilanAdminDto> data = bilanAdminRepository.getBilanAdmin();

        // === Préparation des données ===
        Map<String, Set<String>> structureColonnes = new LinkedHashMap<>();
        Map<String, Map<String, Map<String, Integer>>> dataParEnseignant = new LinkedHashMap<>();
        Map<String, Integer> totalHeuresParSemestre = new HashMap<>();
        int totalHeuresGlobal = 0;
        Set<String> enseignants = new HashSet<>();

        for (BilanAdminDto dto : data) {
            String enseignant = dto.getNomEnseignant();
            String programmeFiliere = dto.getProgrammeFiliere();
            String semestre = dto.getSemestre();
            int heures = Math.toIntExact(dto.getTotalHeures());

            enseignants.add(enseignant);

            structureColonnes
                    .computeIfAbsent(programmeFiliere, k -> new TreeSet<>())
                    .add(semestre);

            dataParEnseignant
                    .computeIfAbsent(enseignant, k -> new HashMap<>())
                    .computeIfAbsent(programmeFiliere, k -> new HashMap<>())
                    .merge(semestre, heures, Integer::sum);

            totalHeuresParSemestre.merge(semestre, heures, Integer::sum);
            totalHeuresGlobal += heures;
        }

        double moyenneHeures = enseignants.isEmpty() ? 0 : (double) totalHeuresGlobal / enseignants.size();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Bilan Admin");

        // === Styles ===
        CellStyle centeredStyle = workbook.createCellStyle();
        centeredStyle.setAlignment(HorizontalAlignment.CENTER);
        centeredStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        centeredStyle.setWrapText(true);

        // Style for main table headers (no color, bold borders)
        CellStyle mainTableHeaderStyle = workbook.createCellStyle();
        mainTableHeaderStyle.setAlignment(HorizontalAlignment.CENTER);
        mainTableHeaderStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        mainTableHeaderStyle.setWrapText(true);
        mainTableHeaderStyle.setBorderTop(BorderStyle.THICK);
        mainTableHeaderStyle.setBorderBottom(BorderStyle.THICK);
        mainTableHeaderStyle.setBorderLeft(BorderStyle.THICK);
        mainTableHeaderStyle.setBorderRight(BorderStyle.THICK);

        // Style for main table value cells (NO COLOR, just borders)
        CellStyle mainTableValueStyle = workbook.createCellStyle();
        mainTableValueStyle.setAlignment(HorizontalAlignment.CENTER);
        mainTableValueStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        mainTableValueStyle.setWrapText(true);
        mainTableValueStyle.setBorderTop(BorderStyle.THICK);
        mainTableValueStyle.setBorderBottom(BorderStyle.THICK);
        mainTableValueStyle.setBorderLeft(BorderStyle.THICK);
        mainTableValueStyle.setBorderRight(BorderStyle.THICK);
        // Removed the light blue color from here

        // Style for TOTAL column (light yellow)
        CellStyle totalStyle = workbook.createCellStyle();
        totalStyle.setAlignment(HorizontalAlignment.CENTER);
        totalStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        totalStyle.setWrapText(true);
        totalStyle.setBorderTop(BorderStyle.THICK);
        totalStyle.setBorderBottom(BorderStyle.THICK);
        totalStyle.setBorderLeft(BorderStyle.THICK);
        totalStyle.setBorderRight(BorderStyle.THICK);
        totalStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Style for positive bilan values (light green)
        CellStyle bilanPositiveStyle = workbook.createCellStyle();
        bilanPositiveStyle.setAlignment(HorizontalAlignment.CENTER);
        bilanPositiveStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        bilanPositiveStyle.setWrapText(true);
        bilanPositiveStyle.setBorderTop(BorderStyle.THICK);
        bilanPositiveStyle.setBorderBottom(BorderStyle.THICK);
        bilanPositiveStyle.setBorderLeft(BorderStyle.THICK);
        bilanPositiveStyle.setBorderRight(BorderStyle.THICK);
        bilanPositiveStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
        bilanPositiveStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Style for negative bilan values (light red)
        CellStyle bilanNegativeStyle = workbook.createCellStyle();
        bilanNegativeStyle.setAlignment(HorizontalAlignment.CENTER);
        bilanNegativeStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        bilanNegativeStyle.setWrapText(true);
        bilanNegativeStyle.setBorderTop(BorderStyle.THICK);
        bilanNegativeStyle.setBorderBottom(BorderStyle.THICK);
        bilanNegativeStyle.setBorderLeft(BorderStyle.THICK);
        bilanNegativeStyle.setBorderRight(BorderStyle.THICK);
        bilanNegativeStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
        bilanNegativeStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // Style for total row (uncolored - just borders)
        CellStyle totalRowStyle = workbook.createCellStyle();
        totalRowStyle.setAlignment(HorizontalAlignment.CENTER);
        totalRowStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        totalRowStyle.setWrapText(true);
        totalRowStyle.setBorderTop(BorderStyle.THICK);
        totalRowStyle.setBorderBottom(BorderStyle.THICK);
        totalRowStyle.setBorderLeft(BorderStyle.THICK);
        totalRowStyle.setBorderRight(BorderStyle.THICK);
        // Removed the light green color - no background color

        Font boldFont = workbook.createFont();
        boldFont.setBold(true);
        centeredStyle.setFont(boldFont);
        mainTableHeaderStyle.setFont(boldFont);
        totalStyle.setFont(boldFont);
        totalRowStyle.setFont(boldFont);
        bilanPositiveStyle.setFont(boldFont);
        bilanNegativeStyle.setFont(boldFont);

        int marginTop = 2;
        int marginLeft = 2;
        int rowIdx = marginTop;

        // ===== PARTIE 1 : HEADER TITLES =====
        // Style for header titles container with bold border
        CellStyle headerContainerStyle = workbook.createCellStyle();
        headerContainerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerContainerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerContainerStyle.setWrapText(true);
        headerContainerStyle.setFont(boldFont);
        headerContainerStyle.setBorderTop(BorderStyle.THICK);
        headerContainerStyle.setBorderBottom(BorderStyle.THICK);
        headerContainerStyle.setBorderLeft(BorderStyle.THICK);
        headerContainerStyle.setBorderRight(BorderStyle.THICK);

        // Determine the container width (same as main table width)
        int containerWidth = 6; // Adjust based on your typical main table width

        // Create first row for title
        Row headerTitle = sheet.createRow(rowIdx++);
        headerTitle.setHeightInPoints(30);

        // Create merged region for title
        sheet.addMergedRegion(new CellRangeAddress(headerTitle.getRowNum(), headerTitle.getRowNum(),
                marginLeft, marginLeft + containerWidth));
        Cell cellTitle = headerTitle.createCell(marginLeft);
        cellTitle.setCellValue("Faculté des Sciences et Techniques");
        cellTitle.setCellStyle(headerContainerStyle);

        // Apply border style to all cells in the merged region
        for (int i = marginLeft; i <= marginLeft + containerWidth; i++) {
            Cell borderCell = headerTitle.getCell(i);
            if (borderCell == null) {
                borderCell = headerTitle.createCell(i);
            }
            borderCell.setCellStyle(headerContainerStyle);
        }

        // Create second row for department charge
        Row headerDepartment = sheet.createRow(rowIdx++);
        headerDepartment.setHeightInPoints(25);

        // Create merged region for department charge
        sheet.addMergedRegion(new CellRangeAddress(headerDepartment.getRowNum(), headerDepartment.getRowNum(),
                marginLeft, marginLeft + containerWidth));
        Cell cellDepartment = headerDepartment.createCell(marginLeft);
        cellDepartment.setCellValue("Charge Horaire totale du Département");
        cellDepartment.setCellStyle(headerContainerStyle);

        // Apply border style to all cells in the merged region
        for (int i = marginLeft; i <= marginLeft + containerWidth; i++) {
            Cell borderCell = headerDepartment.getCell(i);
            if (borderCell == null) {
                borderCell = headerDepartment.createCell(i);
            }
            borderCell.setCellStyle(headerContainerStyle);
        }


        // Create second row for year
        Row headerYear = sheet.createRow(rowIdx++);
        headerYear.setHeightInPoints(25);

        // Create merged region for year
        sheet.addMergedRegion(new CellRangeAddress(headerYear.getRowNum(), headerYear.getRowNum(),
                marginLeft, marginLeft + containerWidth));
        Cell cellYear = headerYear.createCell(marginLeft);
        cellYear.setCellValue("Année Universitaire : 2024-2025");
        cellYear.setCellStyle(headerContainerStyle);

        // Apply border style to all cells in the merged region
        for (int i = marginLeft; i <= marginLeft + containerWidth; i++) {
            Cell borderCell = headerYear.getCell(i);
            if (borderCell == null) {
                borderCell = headerYear.createCell(i);
            }
            borderCell.setCellStyle(headerContainerStyle);
        }

        // === PARTIE 1 : WIDTH CONFIGURATION FOR HEADER TITLES ===
        // Set width for header titles section independently (only for the container area)
        for (int i = marginLeft; i <= marginLeft + containerWidth; i++) {
            sheet.setColumnWidth(i, 18 * 256); // Uniform width for header container
        }

        rowIdx++; // ligne vide

        // ===== PARTIE 2 : MAIN TABLE =====
        // Création des lignes d'en-tête (2 lignes)
        Row headerRow1 = sheet.createRow(rowIdx++);
        Row headerRow2 = sheet.createRow(rowIdx++);
        headerRow1.setHeightInPoints(40);
        headerRow2.setHeightInPoints(40);

        int colIndex = marginLeft;
        int mainTableStartCol = marginLeft;

        // Colonne Enseignant - merge vertically
        Cell enseignantHeader1 = headerRow1.createCell(colIndex);
        enseignantHeader1.setCellValue("Enseignant");
        enseignantHeader1.setCellStyle(mainTableHeaderStyle);

        // Merge Enseignant header vertically
        sheet.addMergedRegion(new CellRangeAddress(headerRow1.getRowNum(), headerRow2.getRowNum(), colIndex, colIndex));

        Cell enseignantHeader2 = headerRow2.createCell(colIndex);
        enseignantHeader2.setCellValue("");
        enseignantHeader2.setCellStyle(mainTableHeaderStyle);

        colIndex++;

        // Colonnes Programme-Filière + Semestres
        for (Map.Entry<String, Set<String>> entry : structureColonnes.entrySet()) {
            String pf = entry.getKey();
            Set<String> semestres = entry.getValue();
            int start = colIndex;

            for (String semestre : semestres) {
                Cell cell = headerRow2.createCell(colIndex);
                cell.setCellValue(semestre);
                cell.setCellStyle(mainTableHeaderStyle);
                colIndex++;
            }

            if (start < colIndex - 1) {
                sheet.addMergedRegion(new CellRangeAddress(headerRow1.getRowNum(), headerRow1.getRowNum(), start, colIndex - 1));
                Cell mergedCell = headerRow1.createCell(start);
                mergedCell.setCellValue(pf);
                mergedCell.setCellStyle(mainTableHeaderStyle);
                // Apply header style to all merged cells
                for (int i = start; i < colIndex; i++) {
                    Cell borderCell = headerRow1.getCell(i);
                    if (borderCell == null) {
                        borderCell = headerRow1.createCell(i);
                    }
                    borderCell.setCellStyle(mainTableHeaderStyle);
                }
            } else {
                Cell singlePfCell = headerRow1.createCell(start);
                singlePfCell.setCellValue(pf);
                singlePfCell.setCellStyle(mainTableHeaderStyle);
            }
        }

        // Colonne Total - merge vertically
        Cell totalHeader1 = headerRow1.createCell(colIndex);
        totalHeader1.setCellValue("Total");
        totalHeader1.setCellStyle(mainTableHeaderStyle);

        // Merge Total header vertically
        sheet.addMergedRegion(new CellRangeAddress(headerRow1.getRowNum(), headerRow2.getRowNum(), colIndex, colIndex));

        Cell totalHeader2 = headerRow2.createCell(colIndex);
        totalHeader2.setCellValue("");
        totalHeader2.setCellStyle(mainTableHeaderStyle);

        colIndex++;

        // Colonne Bilan - merge vertically
        Cell bilanHeader1 = headerRow1.createCell(colIndex);
        bilanHeader1.setCellValue("Bilan");
        bilanHeader1.setCellStyle(mainTableHeaderStyle);

        // Merge Bilan header vertically
        sheet.addMergedRegion(new CellRangeAddress(headerRow1.getRowNum(), headerRow2.getRowNum(), colIndex, colIndex));

        Cell bilanHeader2 = headerRow2.createCell(colIndex);
        bilanHeader2.setCellValue("");
        bilanHeader2.setCellStyle(mainTableHeaderStyle);

        int mainTableEndCol = colIndex;

        // === PARTIE 2 : WIDTH CONFIGURATION FOR MAIN TABLE ===
        // Set widths for main table columns independently (starting after header container)
        sheet.setColumnWidth(mainTableStartCol, 50 * 256); // Enseignant column - double width

        // Programme-Filière and Semestre columns
        for (int i = mainTableStartCol + 1; i < mainTableEndCol - 1; i++) {
            sheet.setColumnWidth(i, 20 * 256); // ~20 characters for data columns - double width
        }

        // Total column
        sheet.setColumnWidth(mainTableEndCol - 1, 24 * 256); // ~24 characters for Total - double width

        // Bilan column
        sheet.setColumnWidth(mainTableEndCol, 24 * 256); // ~24 characters for Bilan - double width

        // Remplissage des données par enseignant
        for (Map.Entry<String, Map<String, Map<String, Integer>>> entry : dataParEnseignant.entrySet()) {
            Row row = sheet.createRow(rowIdx++);
            row.setHeightInPoints(40);
            int total = 0;
            int c = marginLeft;

            Cell nameCell = row.createCell(c++);
            nameCell.setCellValue(entry.getKey());
            nameCell.setCellStyle(mainTableValueStyle);

            Map<String, Map<String, Integer>> mapPF = entry.getValue();

            for (Map.Entry<String, Set<String>> entryPF : structureColonnes.entrySet()) {
                String pf = entryPF.getKey();
                Set<String> semestres = entryPF.getValue();

                for (String semestre : semestres) {
                    Cell cell = row.createCell(c++);
                    int heures = mapPF.getOrDefault(pf, new HashMap<>()).getOrDefault(semestre, 0);
                    cell.setCellValue(heures);
                    cell.setCellStyle(mainTableValueStyle); // Regular cells - no color
                    total += heures;
                }
            }

            // Cellule Total - LIGHT YELLOW
            Cell totalCell = row.createCell(c++);
            totalCell.setCellValue(total);
            totalCell.setCellStyle(totalStyle);

            // Cellule Bilan - GREEN if positive, RED if negative
            Cell bilanCell = row.createCell(c);
            double bilanValue = moyenneHeures - total;
            bilanCell.setCellValue(bilanValue);
            if (bilanValue >= 0) {
                bilanCell.setCellStyle(bilanPositiveStyle);
            } else {
                bilanCell.setCellStyle(bilanNegativeStyle);
            }
        }

        // Ligne des totaux par semestre en bas
        Row totalRow = sheet.createRow(rowIdx++);
        totalRow.setHeightInPoints(40);
        int c = marginLeft;

        Cell totalLabelCell = totalRow.createCell(c++);
        totalLabelCell.setCellValue("Total Heures / Semestre");
        totalLabelCell.setCellStyle(totalRowStyle);

        for (Map.Entry<String, Set<String>> entry : structureColonnes.entrySet()) {
            String pf = entry.getKey();
            Set<String> semestres = entry.getValue();

            for (String semestre : semestres) {
                Cell cell = totalRow.createCell(c++);
                int val = totalHeuresParSemestre.getOrDefault(semestre, 0);
                cell.setCellValue(val);
                cell.setCellStyle(totalRowStyle);
            }
        }

        // Cellule total global
        Cell grandTotalCell = totalRow.createCell(c++);
        grandTotalCell.setCellValue(totalHeuresGlobal);
        grandTotalCell.setCellStyle(totalRowStyle);

        // Cellule vide bilan
        Cell bilanEmptyCell = totalRow.createCell(c);
        bilanEmptyCell.setCellValue("");
        bilanEmptyCell.setCellStyle(totalRowStyle);

        rowIdx++;

        // ===== PARTIE 3 : STATISTICS TABLE =====
        // Styles spécifiques pour la table de statistiques
        CellStyle statsTitleStyle = workbook.createCellStyle();
        statsTitleStyle.cloneStyleFrom(centeredStyle);
        statsTitleStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        statsTitleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        statsTitleStyle.setFont(boldFont);

        CellStyle statsHeaderStyle = workbook.createCellStyle();
        statsHeaderStyle.cloneStyleFrom(centeredStyle);
        statsHeaderStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        statsHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        statsHeaderStyle.setFont(boldFont);
        statsHeaderStyle.setBorderTop(BorderStyle.THIN);
        statsHeaderStyle.setBorderBottom(BorderStyle.THIN);
        statsHeaderStyle.setBorderLeft(BorderStyle.THIN);
        statsHeaderStyle.setBorderRight(BorderStyle.THIN);

        CellStyle statsValueStyle = workbook.createCellStyle();
        statsValueStyle.cloneStyleFrom(centeredStyle);
        statsValueStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        statsValueStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        statsValueStyle.setBorderTop(BorderStyle.THIN);
        statsValueStyle.setBorderBottom(BorderStyle.THIN);
        statsValueStyle.setBorderLeft(BorderStyle.THIN);
        statsValueStyle.setBorderRight(BorderStyle.THIN);

        // === PARTIE 3 : WIDTH CONFIGURATION FOR STATISTICS TABLE ===
        // Position and width configuration for statistics section (independent from other sections)
        int statsCol1 = marginLeft;
        int statsCol2 = marginLeft + 1;

        // Set independent widths for statistics table only
        sheet.setColumnWidth(statsCol1, 30 * 256); // ~30 characters for statistics labels
        sheet.setColumnWidth(statsCol2, 18 * 256); // ~18 characters for statistics values

        // Titre statistiques (fusion de 2 colonnes)
        Row statsTitle = sheet.createRow(rowIdx++);
        statsTitle.setHeightInPoints(30);
        Cell statsTitleCell = statsTitle.createCell(statsCol1);
        statsTitleCell.setCellValue("Statistiques Globales");
        statsTitleCell.setCellStyle(statsTitleStyle);
        sheet.addMergedRegion(new CellRangeAddress(statsTitle.getRowNum(), statsTitle.getRowNum(), statsCol1, statsCol2));

        // Données statistiques - ligne 1
        Row statsRow1 = sheet.createRow(rowIdx++);
        statsRow1.setHeightInPoints(25);
        Cell cell1_1 = statsRow1.createCell(statsCol1);
        cell1_1.setCellValue("Nombre total d'heures enseignées");
        cell1_1.setCellStyle(statsValueStyle);
        Cell cell1_2 = statsRow1.createCell(statsCol2);
        cell1_2.setCellValue(totalHeuresGlobal);
        cell1_2.setCellStyle(statsValueStyle);

        // Données statistiques - ligne 2
        Row statsRow2 = sheet.createRow(rowIdx++);
        statsRow2.setHeightInPoints(25);
        Cell cell2_1 = statsRow2.createCell(statsCol1);
        cell2_1.setCellValue("Nombre total d'enseignants");
        cell2_1.setCellStyle(statsValueStyle);
        Cell cell2_2 = statsRow2.createCell(statsCol2);
        cell2_2.setCellValue(enseignants.size());
        cell2_2.setCellStyle(statsValueStyle);

        // Données statistiques - ligne 3
        Row statsRow3 = sheet.createRow(rowIdx++);
        statsRow3.setHeightInPoints(25);
        Cell cell3_1 = statsRow3.createCell(statsCol1);
        cell3_1.setCellValue("Moyenne des heures par enseignant");
        cell3_1.setCellStyle(statsValueStyle);
        Cell cell3_2 = statsRow3.createCell(statsCol2);
        cell3_2.setCellValue(moyenneHeures);
        cell3_2.setCellStyle(statsValueStyle);

        // Optional: Reset widths for columns beyond statistics table to avoid interference
        for (int i = statsCol2 + 1; i <= mainTableEndCol; i++) {
            if (i <= mainTableEndCol) {
                // Preserve main table widths, but you can adjust if needed
                continue;
            }
        }

        // Enregistrement du fichier Excel
        workbook.write(outputStream);
        workbook.close();
    }

}