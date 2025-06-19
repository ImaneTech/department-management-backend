package com.university.deptmgmt.department_management_backend.service;

import com.itextpdf.text.Document;
import com.university.deptmgmt.department_management_backend.repository.EnseignantRepository;
import com.university.deptmgmt.department_management_backend.repository.PVRepository;
import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.PV;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import com.itextpdf.text.pdf.PdfWriter;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.poi.util.Units;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;

@Service
public class PVService {

    @Autowired
    private PVRepository pvRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    public PV savePV(PV pv, List<Long> presentsIds, List<Long> absentsIds) {
        List<EnseignantEntity> presents = enseignantRepository.findAllById(presentsIds);
        List<EnseignantEntity> absents = enseignantRepository.findAllById(absentsIds);

        pv.setPersonnesPresentes(presents);
        pv.setPersonnesAbsentes(absents);

        return pvRepository.save(pv);
    }

    public byte[] generatePdf(PV pv) throws DocumentException, IOException {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, byteArrayOutputStream);
            document.open();

        // Table à 3 colonnes : logo gauche, titre centre, logo droite
        PdfPTable headerTable = new PdfPTable(3);
        headerTable.setWidthPercentage(100);
// Réduire l'espace entre colonne 2 et 3 : diminuer la largeur du centre
        headerTable.setWidths(new int[]{2, 3, 2}); // ou essayer {1, 3, 1}

// Logo gauche
        Image leftLogo = Image.getInstance(
                getClass().getClassLoader().getResource("static/images/logo_usms.png")
        );
        leftLogo.scaleToFit(120f, 80f);
        PdfPCell leftLogoCell = new PdfPCell(leftLogo);
        leftLogoCell.setBorder(Rectangle.NO_BORDER);
        leftLogoCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        leftLogoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        leftLogoCell.setPadding(5f);

// Titre centré
        Paragraph headerText = new Paragraph(
                "Université Sultan Moulay Slimane\nFaculté des Sciences et Techniques\nBéni Mellal",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)
        );
        headerText.setAlignment(Element.ALIGN_CENTER);
        PdfPCell centerCell = new PdfPCell();
        centerCell.addElement(headerText);
        centerCell.setBorder(Rectangle.NO_BORDER);
        centerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        centerCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        centerCell.setPadding(5f);

// Logo droite - Version nettoyée
        Image rightLogo = Image.getInstance(
                getClass().getClassLoader().getResource("static/images/logo_fstt.png")
        );
        rightLogo.scaleToFit(150f, 50f);
// Set the image alignment directly
        rightLogo.setAlignment(Image.ALIGN_RIGHT | Image.ALIGN_MIDDLE);

        PdfPCell rightLogoCell = new PdfPCell(rightLogo);
        rightLogoCell.setBorder(Rectangle.NO_BORDER);
        rightLogoCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightLogoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        rightLogoCell.setPadding(5f);

// Add cells to table
        headerTable.addCell(leftLogoCell);
        headerTable.addCell(centerCell);
        headerTable.addCell(rightLogoCell);

// Optional: Set table spacing
        headerTable.setSpacingAfter(10f);
        document.add(headerTable);
            // Ligne de séparation
        Paragraph line = new Paragraph("_____________________________________________________________________________");
        line.setAlignment(Element.ALIGN_CENTER);
        line.setSpacingBefore(10f);
        line.setSpacingAfter(10f);
        document.add(line);

        // Titre principal en gras
        Paragraph title = new Paragraph("PROCÈS-VERBAL\n DE RÉUNION\nN°" + pv.getIdPV(),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20f);
        document.add(title);

        // Informations de la réunion avec labels en gras
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

        Paragraph reunionInfo = new Paragraph();
        reunionInfo.add(new Phrase("Réunion de : ", boldFont));
        reunionInfo.add(new Phrase(pv.getSujet(), normalFont));
        document.add(reunionInfo);

        Paragraph dateInfo = new Paragraph();
        dateInfo.add(new Phrase("Date : ", boldFont));
        dateInfo.add(new Phrase(pv.getDate().toString(), normalFont));
        document.add(dateInfo);

        Paragraph heureInfo = new Paragraph();
        heureInfo.add(new Phrase("Heure : ", boldFont));
        heureInfo.add(new Phrase(String.valueOf(pv.getHeure()), normalFont));
        document.add(heureInfo);

        Paragraph lieuInfo = new Paragraph();
        lieuInfo.add(new Phrase("Lieu : ", boldFont));
        lieuInfo.add(new Phrase(pv.getLieu(), normalFont));
        lieuInfo.setSpacingAfter(15f);
        document.add(lieuInfo);

        // Participants
        String presents = pv.getPersonnesPresentes().stream()
                .map(p -> "Pr. " + p.getNom() + " " + p.getPrenom())
                .collect(Collectors.joining(", "));

        String absents = pv.getPersonnesAbsentes().stream()
                .map(p -> "Pr. " + p.getNom() + " " + p.getPrenom())
                .collect(Collectors.joining(", "));

        Paragraph presentsInfo = new Paragraph();
        presentsInfo.add(new Phrase("Enseignants Présentes : ", boldFont));
        presentsInfo.add(new Phrase(presents, normalFont));
        document.add(presentsInfo);

        Paragraph absentsInfo = new Paragraph();
        absentsInfo.add(new Phrase("Enseignants Absentes : ", boldFont));
        absentsInfo.add(new Phrase(absents, normalFont));
        absentsInfo.setSpacingAfter(15f);
        document.add(absentsInfo);

        // Ordre du jour
        Paragraph ordreTitle = new Paragraph("Ordre du Jour :", boldFont);
        ordreTitle.setSpacingAfter(5f);
        document.add(ordreTitle);

        if (pv.getOrdreDuJour() != null && !pv.getOrdreDuJour().isEmpty()) {
            String[] lignes = pv.getOrdreDuJour().split("\\r?\\n");
            for (String ligne : lignes) {
                Paragraph item = new Paragraph("• " + ligne.trim(), normalFont);
                item.setIndentationLeft(20f);
                document.add(item);
            }
        } else {
            Paragraph item = new Paragraph("• -", normalFont);
            item.setIndentationLeft(20f);
            document.add(item);
        }

        // Décisions
        Paragraph decisionsTitle = new Paragraph("Décisions prises / Actions à entreprendre :", boldFont);
        decisionsTitle.setSpacingBefore(15f);
        decisionsTitle.setSpacingAfter(5f);
        document.add(decisionsTitle);

        if (pv.getDecisions() != null && !pv.getDecisions().isEmpty()) {
            for (String d : pv.getDecisions().split(";")) {
                Paragraph item = new Paragraph("• " + d.trim(), normalFont);
                item.setIndentationLeft(20f);
                document.add(item);
            }
        } else {
            Paragraph item = new Paragraph("• -", normalFont);
            item.setIndentationLeft(20f);
            document.add(item);
        }

        // Remarques
        Paragraph remarquesTitle = new Paragraph("Remarques :", boldFont);
        remarquesTitle.setSpacingBefore(15f);
        remarquesTitle.setSpacingAfter(5f);
        document.add(remarquesTitle);

        if (pv.getRemarques() != null && !pv.getRemarques().isEmpty()) {
            String[] lignesRemarques = pv.getRemarques().split("\\r?\\n");
            for (String ligne : lignesRemarques) {
                Paragraph item = new Paragraph("• " + ligne.trim(), normalFont);
                item.setIndentationLeft(20f);
                document.add(item);
            }
        } else {
            Paragraph item = new Paragraph("• -", normalFont);
            item.setIndentationLeft(20f);
            document.add(item);
        }

        // Date prochaine réunion
        Paragraph prochaineReunion = new Paragraph();
        prochaineReunion.setSpacingBefore(20f);
        prochaineReunion.add(new Phrase("Date de la Prochaine Réunion : ", boldFont));
        prochaineReunion.add(new Phrase(
                (pv.getDateProchaine() != null ? pv.getDateProchaine().toString() : "-"),
                normalFont
        ));
        document.add(prochaineReunion);

        // Signature
        Paragraph signature = new Paragraph("Signature", boldFont);
        signature.setAlignment(Element.ALIGN_RIGHT);
        signature.setSpacingBefore(30f);
        document.add(signature);

        document.close();
        return byteArrayOutputStream.toByteArray();
    }

    public byte[] generateWord(PV pv) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        XWPFDocument document = new XWPFDocument();

        // 1. Header avec logos à gauche
        XWPFTable headerTable = document.createTable(1, 2);
        headerTable.setWidth("100%");

        // Logos à gauche
        XWPFTableCell logoCell = headerTable.getRow(0).getCell(0);
        XWPFParagraph logoPara = logoCell.getParagraphs().get(0);
        logoPara.setAlignment(ParagraphAlignment.LEFT);

        try (InputStream leftImageStream = new FileInputStream("src/main/resources/static/images/logo_usms.png")) {
            XWPFRun leftImageRun = logoPara.createRun();
            leftImageRun.addPicture(leftImageStream, XWPFDocument.PICTURE_TYPE_PNG, "logo_usms.png",
                    Units.toEMU(80), Units.toEMU(60));
            leftImageRun.addTab();
            leftImageRun.addTab();
        } catch (InvalidFormatException e) {
            throw new IOException("Invalid image format", e);
        }

        try (InputStream rightImageStream = new FileInputStream("src/main/resources/static/images/logo_fstt.png")) {
            XWPFRun rightImageRun = logoPara.createRun();
            rightImageRun.addPicture(rightImageStream, XWPFDocument.PICTURE_TYPE_PNG, "logo_fstt.png",
                    Units.toEMU(80), Units.toEMU(60));
        } catch (InvalidFormatException e) {
            throw new IOException("Invalid image format", e);
        }

        // Texte d'en-tête centré
        XWPFParagraph centerText = headerTable.getRow(0).getCell(1).getParagraphs().get(0);
        centerText.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun centerRun = centerText.createRun();
        centerRun.setBold(true);
        centerRun.setFontSize(14);
        centerRun.setText("Université Sultan Moulay Slimane");
        centerRun.addBreak();
        centerRun.setText("Faculté des Sciences et Techniques");
        centerRun.addBreak();
        centerRun.setText("Béni Mellal");

        // Ligne de séparation
        XWPFParagraph separatorLine = document.createParagraph();
        separatorLine.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun separatorRun = separatorLine.createRun();
        separatorRun.setText("_____________________________________________________________________________");

        // 2. Titre principal
        XWPFParagraph title = document.createParagraph();
        title.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun titleRun = title.createRun();
        titleRun.setBold(true);
        titleRun.setFontSize(16);
        titleRun.setText("PROCÈS-VERBAL DE RÉUNION");
        titleRun.addBreak();
        titleRun.setText("N°" + pv.getIdPV());

        // Espaces
        document.createParagraph().createRun().addBreak();

        // 3. Informations de la réunion avec labels en gras
        createBoldLabelParagraph(document, "Réunion de : ", pv.getSujet());
        createBoldLabelParagraph(document, "Date : ", pv.getDate().toString());
        createBoldLabelParagraph(document, "Heure : ", String.valueOf(pv.getHeure()));
        createBoldLabelParagraph(document, "Lieu : ", pv.getLieu());

        document.createParagraph().createRun().addBreak();

        // 4. Participants
        String presents = pv.getPersonnesPresentes().stream()
                .map(p -> "Pr. " + p.getNom() + " " + p.getPrenom())
                .collect(Collectors.joining(", "));
        String absents = pv.getPersonnesAbsentes().stream()
                .map(p -> "Pr. " + p.getNom() + " " + p.getPrenom())
                .collect(Collectors.joining(", "));

        createBoldLabelParagraph(document, "Personnes Présentes : ", presents);
        createBoldLabelParagraph(document, "Personnes Absentes : ", absents);

        document.createParagraph().createRun().addBreak();

        // 5. Ordre du Jour
        createBoldParagraph(document, "Ordre du Jour :");
        if (pv.getOrdreDuJour() != null && !pv.getOrdreDuJour().isEmpty()) {
            for (String item : pv.getOrdreDuJour().split("\\r?\\n")) {
                createBulletParagraph(document, item.trim());
            }
        } else {
            createBulletParagraph(document, "-");
        }
        document.createParagraph().createRun().addBreak();

        // 6. Décisions
        createBoldParagraph(document, "Décisions prises / Actions à entreprendre :");
        if (pv.getDecisions() != null && !pv.getDecisions().isEmpty()) {
            for (String d : pv.getDecisions().split(";")) {
                createBulletParagraph(document, d.trim());
            }
        } else {
            createBulletParagraph(document, "-");
        }
        document.createParagraph().createRun().addBreak();

        // 7. Remarques
        createBoldParagraph(document, "Remarques :");
        if (pv.getRemarques() != null && !pv.getRemarques().isEmpty()) {
            for (String remarque : pv.getRemarques().split("\\r?\\n")) {
                createBulletParagraph(document, remarque.trim());
            }
        } else {
            createBulletParagraph(document, "-");
        }
        document.createParagraph().createRun().addBreak();

        // 8. Prochaine réunion
        createBoldLabelParagraph(document, "Date de la Prochaine Réunion : ",
                (pv.getDateProchaine() != null ? pv.getDateProchaine().toString() : "-"));

        // Signature alignée à droite
        XWPFParagraph signaturePara = document.createParagraph();
        signaturePara.setAlignment(ParagraphAlignment.RIGHT);
        XWPFRun signatureRun = signaturePara.createRun();
        signatureRun.setBold(true);
        signatureRun.setText("Signature");

        document.write(byteArrayOutputStream);
        document.close();
        return byteArrayOutputStream.toByteArray();
    }

    // Méthodes utilitaires pour Word
    private void createParagraph(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.createRun().setText(text);
    }

    private void createBoldParagraph(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setBold(true);
        run.setText(text);
    }

    private void createBoldLabelParagraph(XWPFDocument document, String boldLabel, String normalText) {
        XWPFParagraph paragraph = document.createParagraph();

        XWPFRun boldRun = paragraph.createRun();
        boldRun.setBold(true);
        boldRun.setText(boldLabel);

        XWPFRun normalRun = paragraph.createRun();
        normalRun.setText(normalText);
    }

    private void createBulletParagraph(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setIndentationLeft(400); // Indentation pour les puces
        XWPFRun run = paragraph.createRun();
        run.setText("• " + text);
    }

    @Transactional
    public Optional<PV> getPVById(Long id) {
        Optional<PV> optionalPV = pvRepository.findById(id);
        optionalPV.ifPresent(pv -> {
            pv.getPersonnesPresentes().size();
            pv.getPersonnesAbsentes().size();
        });
        return optionalPV;
    }
}