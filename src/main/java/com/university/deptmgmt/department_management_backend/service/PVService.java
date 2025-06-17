package com.university.deptmgmt.department_management_backend.service;
import com.university.deptmgmt.department_management_backend.repository.EnseignantRepository;
import com.university.deptmgmt.department_management_backend.repository.PVRepository;
import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import com.university.deptmgmt.department_management_backend.model.PV;
import com.university.deptmgmt.department_management_backend.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

import com.itextpdf.text.DocumentException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.stream.Collectors;

import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.*;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

import org.apache.poi.util.Units;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import com.itextpdf.text.Document;

import java.io.FileInputStream;
import java.io.InputStream;

import com.itextpdf.text.Element;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Phrase;

@Service
public class PVService {
    private static final Logger logger = LoggerFactory.getLogger(PVService.class);
    private final PVRepository pvRepository;
    private final EnseignantRepository enseignantRepository;

    @Autowired
    public PVService(PVRepository pvRepository, EnseignantRepository enseignantRepository) {
        this.pvRepository = pvRepository;
        this.enseignantRepository = enseignantRepository;
    }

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

        PdfPTable headerTable = new PdfPTable(3);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new int[]{1, 3, 1});

// LEFT LOGO (USMS)
        Image leftLogo = Image.getInstance(
                getClass().getClassLoader().getResource("static/images/logo_usms.png")
        );
        leftLogo.scaleToFit(100f, 60f); // max width = 100, max height = 60
        PdfPCell leftCell = new PdfPCell(leftLogo);
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        leftCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        leftCell.setPaddingLeft(5f);

// CENTER TEXT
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

// RIGHT LOGO (FST)
        Image rightLogo = Image.getInstance(
                getClass().getClassLoader().getResource("static/images/logo_fstt.png")
        );
        rightLogo.scaleToFit(120f, 60f); // FST est plus large à la base
        PdfPCell rightCell = new PdfPCell(rightLogo);
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        rightCell.setPaddingRight(5f);

// ADD TO TABLE
        headerTable.addCell(leftCell);
        headerTable.addCell(centerCell);
        headerTable.addCell(rightCell);

        document.add(headerTable);

        // Séparateur
        Paragraph line = new Paragraph("__________________________________________________________________________");
        line.setAlignment(Element.ALIGN_CENTER);
        document.add(line);

        // --------- TITRE ---------
        Paragraph title = new Paragraph("PROCÈS-VERBAL\nDE RÉUNION\nN°" + pv.getIdPV(),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14));
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(Chunk.NEWLINE);

        // --------- CONTENU ---------
        document.add(new Paragraph("Réunion de " +pv.getSujet()));
        document.add(new Paragraph("Date         : " + pv.getDate()));
        document.add(new Paragraph("Heure        : " + pv.getHeure()));
        document.add(new Paragraph("Lieu         : " + pv.getLieu()));
        document.add(Chunk.NEWLINE);

        String presents = pv.getPersonnesPresentes().stream()
                .map(p -> "Pr." + p.getNom()).collect(Collectors.joining(" , "));
        String absents = pv.getPersonnesAbsentes().stream()
                .map(p -> "Pr." + p.getNom()).collect(Collectors.joining(" , "));

        document.add(new Paragraph("Personnes Présentes : " + presents));
        document.add(new Paragraph("Personnes Absentes  : " + absents));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Ordre du Jour :"));
        document.add(new Paragraph(pv.getOrdreDuJour()));
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Décisions prises / Actions à entreprendre :"));
        for (String d : pv.getDecisions().split(";")) {
            document.add(new Paragraph("• " + d.trim()));
        }
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Remarques :"));
        if (pv.getRemarques() != null && !pv.getRemarques().isEmpty()) {
            document.add(new Paragraph(pv.getRemarques()));
        } else {
            document.add(new Paragraph("-"));
        }

        document.add(Chunk.NEWLINE);

        // --------- FIN ---------
        document.add(new Paragraph("Date de la Prochaine Réunion : " +
                (pv.getDateProchaine() != null ? pv.getDateProchaine().toString() : "-")));

        Paragraph signature = new Paragraph("Signature");
        signature.setAlignment(Element.ALIGN_RIGHT);
        document.add(signature);

        // --------- Tableau de Signatures ---------
        document.add(Chunk.NEWLINE);

        PdfPTable signatureTable = new PdfPTable(2); // 2 colonnes : Participant, Signature
        signatureTable.setWidthPercentage(100);
        signatureTable.setSpacingBefore(10f);

// Entêtes
        PdfPCell participantHeader = new PdfPCell(new Phrase("Participant"));
        PdfPCell signHeader = new PdfPCell(new Phrase("Signature"));
        participantHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
        signHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
        participantHeader.setMinimumHeight(25f);
        signHeader.setMinimumHeight(25f);
        signatureTable.addCell(participantHeader);
        signatureTable.addCell(signHeader);

// Lignes : un par participant présent
        for (EnseignantEntity prof : pv.getPersonnesPresentes()) {
            PdfPCell nameCell = new PdfPCell(new Phrase("Pr. " + prof.getNom()+ prof.getPrenom()));
            PdfPCell signCell = new PdfPCell(new Phrase(""));

            nameCell.setMinimumHeight(35f);
            signCell.setMinimumHeight(35f);

            signatureTable.addCell(nameCell);
            signatureTable.addCell(signCell);
        }

        document.add(signatureTable);

        document.close();
        return byteArrayOutputStream.toByteArray();
    }

    public byte[] generateWord(PV pv) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        XWPFDocument document = new XWPFDocument();

        // 1. En-tête : logos et titre
        XWPFTable headerTable = document.createTable(1, 3);
        headerTable.setWidth("100%");

        // Logo gauche
        try (InputStream imageStream = new FileInputStream("src/main/resources/static/images/logo_fstt.png")) {
            XWPFRun imageRun = headerTable.getRow(0).getCell(0).addParagraph().createRun();
            imageRun.addPicture(imageStream, XWPFDocument.PICTURE_TYPE_JPEG, "logo_usms.png", Units.toEMU(100), Units.toEMU(60));
        } catch (InvalidFormatException e) {
            throw new IOException("Invalid image format", e);
        }

        // Texte au centre
        XWPFParagraph centerText = headerTable.getRow(0).getCell(1).addParagraph();
        centerText.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun centerRun = centerText.createRun();
        centerRun.setBold(true);
        centerRun.setText("Université Sultan Moulay Slimane");
        centerRun.addBreak();
        centerRun.setText("Faculté des Sciences et Techniques");
        centerRun.addBreak();
        centerRun.setText("Béni Mellal");

        // Logo droit
        try (InputStream imageStream = new FileInputStream("src/main/resources/static/images/logo_fstt.png")) {
            XWPFRun imageRun = headerTable.getRow(0).getCell(2).addParagraph().createRun();
            imageRun.addPicture(imageStream, XWPFDocument.PICTURE_TYPE_JPEG, "logo-fstt.png", Units.toEMU(100), Units.toEMU(60));
        } catch (InvalidFormatException e) {
            throw new IOException("Invalid image format", e);
        }

        // 2. Titre principal
        XWPFParagraph title = document.createParagraph();
        title.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun titleRun = title.createRun();
        titleRun.setBold(true);
        titleRun.setFontSize(14);
        titleRun.setText("PROCÈS-VERBAL");
        titleRun.addBreak();
        titleRun.setText("DE RÉUNION");
        titleRun.addBreak();
        titleRun.setText("N°" + pv.getIdPV());

        // Espace
        document.createParagraph().createRun().addBreak();

        // 3. Infos de la réunion
        createParagraph(document, "Réunion de " +pv.getSujet());
        createParagraph(document, "Date         : " + pv.getDate());
        createParagraph(document, "Heure        : " + pv.getHeure());
        createParagraph(document, "Lieu         : " + pv.getLieu());

        document.createParagraph().createRun().addBreak();

        // 4. Présences
        String presents = pv.getPersonnesPresentes().stream().map(p -> "Pr." + p.getNom()).collect(Collectors.joining(" , "));
        String absents = pv.getPersonnesAbsentes().stream().map(p -> "Pr." + p.getNom()).collect(Collectors.joining(" , "));
        createParagraph(document, "Personnes Présentes : " + presents);
        createParagraph(document, "Personnes Absentes  : " + absents);

        document.createParagraph().createRun().addBreak();

        // 5. Ordre du jour
        createParagraph(document, "Ordre du Jour :");
        createParagraph(document, pv.getOrdreDuJour());

        document.createParagraph().createRun().addBreak();

        // 6. Décisions
        createParagraph(document, "Décisions prises / Actions à entreprendre :");
        for (String d : pv.getDecisions().split(";")) {
            createParagraph(document, "• " + d.trim());
        }

        document.createParagraph().createRun().addBreak();

        // 7. Remarques
        createParagraph(document, "Remarques :");
        if (pv.getRemarques() != null && !pv.getRemarques().isEmpty()) {
            createParagraph(document, pv.getRemarques());
        } else {
            createParagraph(document, "-");
        }

        document.createParagraph().createRun().addBreak();

        // 8. Prochaine réunion (aligné à gauche)
        XWPFParagraph nextMeetingPara = document.createParagraph();
        nextMeetingPara.setAlignment(ParagraphAlignment.LEFT);
        XWPFRun nextMeetingRun = nextMeetingPara.createRun();
        nextMeetingRun.setText("Date de la Prochaine Réunion : " +
                (pv.getDateProchaine() != null ? pv.getDateProchaine().toString() : "-"));

// Signature (aligné à droite)
        XWPFParagraph signaturePara = document.createParagraph();
        signaturePara.setAlignment(ParagraphAlignment.RIGHT);
        XWPFRun signatureRun = signaturePara.createRun();
        signatureRun.setText("Signature");

// Espace avant tableau
        document.createParagraph().createRun().addBreak();

// --------- Tableau de Signatures ---------
        XWPFTable signatureTable = document.createTable(pv.getPersonnesPresentes().size() + 1, 2);

// Entêtes
        signatureTable.getRow(0).getCell(0).setText("Participant");
        signatureTable.getRow(0).getCell(1).setText("Signature");

// Remplir avec les participants présents
        int rowIndex = 1;
        for (EnseignantEntity prof : pv.getPersonnesPresentes()) {
            XWPFTableRow row = signatureTable.getRow(rowIndex);

            XWPFParagraph namePara = row.getCell(0).getParagraphs().get(0);
            namePara.setSpacingAfter(200); // espace vertical (~10pt)
            namePara.setSpacingBefore(200);
            XWPFRun nameRun = namePara.createRun();
            nameRun.setText("Pr. " + prof.getNom());

            XWPFParagraph signPara = row.getCell(1).getParagraphs().get(0);
            signPara.setSpacingAfter(200);
            signPara.setSpacingBefore(200);
            XWPFRun signRun = signPara.createRun();
            signRun.setText(""); // vide pour signature

            rowIndex++;
        }


        // Finaliser
        document.write(byteArrayOutputStream);
        return byteArrayOutputStream.toByteArray();
    }

    private void createParagraph(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.createRun().setText(text);
    }

    @Transactional
    public Optional<PV> getPVById(Long id) {
        Optional<PV> optionalPV = pvRepository.findById(id);
        optionalPV.ifPresent(pv -> {
            pv.getPersonnesPresentes().size(); // now safe
            pv.getPersonnesAbsentes().size();
        });
        return optionalPV;
    }

    @Transactional
    public PV addPV(PV pv, User user) {
        logger.info("Adding new PV for user: {}", user.getEmail());
        pv.setUser(user);
        return pvRepository.save(pv);
    }

    public List<PV> getAllPVs(User user) {
        logger.info("Getting all PVs for user: {}", user.getEmail());
        return pvRepository.findByUser(user);
    }

    public PV getPVById(Long id, User user) {
        logger.info("Getting PV with id: {} for user: {}", id, user.getEmail());
        return pvRepository.findById(id)
                .filter(pv -> pv.getUser().equals(user))
                .orElseThrow(() -> new RuntimeException("PV not found or access denied"));
    }

    @Transactional
    public PV updatePV(Long id, PV pvDetails, User user) {
        logger.info("Updating PV with id: {} for user: {}", id, user.getEmail());
        return pvRepository.findById(id)
                .filter(pv -> pv.getUser().equals(user))
                .map(pv -> {
                    pv.setSujet(pvDetails.getSujet());
                    pv.setDate(pvDetails.getDate());
                    pv.setHeure(pvDetails.getHeure());
                    pv.setLieu(pvDetails.getLieu());
                    pv.setPersonnesPresentes(pvDetails.getPersonnesPresentes());
                    pv.setPersonnesAbsentes(pvDetails.getPersonnesAbsentes());
                    pv.setOrdreDuJour(pvDetails.getOrdreDuJour());
                    pv.setDecisions(pvDetails.getDecisions());
                    pv.setRemarques(pvDetails.getRemarques());
                    pv.setDateProchaine(pvDetails.getDateProchaine());
                    return pvRepository.save(pv);
                })
                .orElseThrow(() -> new RuntimeException("PV not found or access denied"));
    }

    @Transactional
    public void deletePV(Long id, User user) {
        logger.info("Deleting PV with id: {} for user: {}", id, user.getEmail());
        pvRepository.findById(id)
                .filter(pv -> pv.getUser().equals(user))
                .ifPresentOrElse(
                    pv -> pvRepository.delete(pv),
                    () -> { throw new RuntimeException("PV not found or access denied"); }
                );
    }
}





