package com.university.deptmgmt.department_management_backend.service;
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
import org.apache.poi.xwpf.usermodel.XWPFParagraph;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;



import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.util.Units;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import com.itextpdf.text.Document;

import java.io.FileInputStream;
import java.io.InputStream;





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

        // --------- LOGOS & EN-TÊTE ---------
        PdfPTable headerTable = new PdfPTable(3);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new int[]{2, 5, 2});


// --------- Logo gauche ---------
        Image leftLogo = Image.getInstance(
                getClass().getClassLoader().getResource("static/images/logo_usms.png")
        );
        leftLogo.scaleAbsolute(150f, (107f / 345f) * 150f);
        PdfPCell leftCell = new PdfPCell(leftLogo);
        leftCell.setBorder(Rectangle.NO_BORDER);
        leftCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        leftCell.setPadding(3f);
        leftLogo.setAlignment(Image.ALIGN_LEFT);
        leftCell.setHorizontalAlignment(Element.ALIGN_LEFT);



// --------- Texte central ---------
        Paragraph headerText = new Paragraph("Université Sultan Moulay Slimane\nFaculté des Sciences et Techniques\nBéni Mellal",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
        headerText.setAlignment(Element.ALIGN_CENTER);
        PdfPCell centerCell = new PdfPCell();
        centerCell.addElement(headerText);
        centerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        centerCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        centerCell.setBorder(Rectangle.NO_BORDER);
        centerCell.setPadding(3f);

// --------- Logo droite ---------
        Image rightLogo = Image.getInstance(
                getClass().getClassLoader().getResource("static/images/logo_fstt.png")
        );
        rightLogo.scaleAbsolute(150f, (168f / 651f) * 150f);
        rightLogo.setAlignment(Image.ALIGN_RIGHT);

        PdfPCell rightCell = new PdfPCell();
        rightCell.addElement(rightLogo);
        rightCell.setBorder(Rectangle.NO_BORDER);
        rightCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        rightCell.setPadding(3f);
        rightLogo.setAlignment(Image.ALIGN_RIGHT);
        rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);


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
        document.add(new Paragraph("Réunion de .........................................."));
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

        document.close();
        return byteArrayOutputStream.toByteArray();
    }


/*
    public byte[] generatePdf(PV pv) throws DocumentException, IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, byteArrayOutputStream);
        document.open();

        // Ajouter le titre centré
        Paragraph title = new Paragraph("PROCÈS-VERBAL\nDE RÉUNION\nN°" + pv.getIdPV());
        title.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(title);

        document.add(new Paragraph(" ")); // espace

        // Données de la réunion
        document.add(new Paragraph("Réunion de .........................................."));
        document.add(new Paragraph("Date         : " + pv.getDate()));
        document.add(new Paragraph("Heure        : " + pv.getHeure()));
        document.add(new Paragraph("Lieu         : " + pv.getLieu()));
        document.add(new Paragraph(" ")); // espace

        // Présents et absents
        String presents = pv.getPersonnesPresentes().stream().map(p -> "Pr." + p.getNom()).collect(Collectors.joining(" , "));
        String absents = pv.getPersonnesAbsentes().stream().map(p -> "Pr." + p.getNom()).collect(Collectors.joining(" , "));
        document.add(new Paragraph("Personnes Présentes : " + presents));
        document.add(new Paragraph("Personnes Absentes  : " + absents));
        document.add(new Paragraph(" "));

        // Ordre du jour
        document.add(new Paragraph("Ordre du Jour :"));
        document.add(new Paragraph(pv.getOrdreDuJour()));
        document.add(new Paragraph(" "));

        // Décisions
        document.add(new Paragraph("Décisions prises / Actions à entreprendre :"));
        for (String d : pv.getDecisions().split(";")) {
            document.add(new Paragraph("• " + d.trim()));
        }
        document.add(new Paragraph(" "));

        // Remarques
        document.add(new Paragraph("Remarques :"));
        if (pv.getRemarques() != null && !pv.getRemarques().isEmpty()) {
            document.add(new Paragraph(pv.getRemarques()));
        } else {
            document.add(new Paragraph("-"));
        }

        document.add(new Paragraph(" "));

        // Prochaine réunion et signature
        document.add(new Paragraph("Date de la Prochaine Réunion : " + (pv.getDateProchaine() != null ? pv.getDateProchaine() : "-")));
        Paragraph signature = new Paragraph("Signature");
        signature.setAlignment(Paragraph.ALIGN_RIGHT);
        document.add(signature);

        document.close();
        return byteArrayOutputStream.toByteArray();
    }
*/
    public byte[] generateWord(PV pv) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        XWPFDocument document = new XWPFDocument();

        // 1. En-tête : logos et titre
        XWPFTable headerTable = document.createTable(1, 3);
        headerTable.setWidth("100%");

        // Logo gauche
        try (InputStream imageStream = new FileInputStream("src/main/resources/static/images/logo_usms.png")) {
            XWPFParagraph leftPara = headerTable.getRow(0).getCell(0).addParagraph();
            leftPara.setAlignment(ParagraphAlignment.LEFT);

            XWPFRun imageRun = leftPara.createRun();
            imageRun.addPicture(imageStream, XWPFDocument.PICTURE_TYPE_PNG, "logo_usms.png", Units.toEMU(120), Units.toEMU(80));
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
            XWPFParagraph rightPara = headerTable.getRow(0).getCell(2).addParagraph();
            rightPara.setAlignment(ParagraphAlignment.RIGHT);

            XWPFRun imageRun = rightPara.createRun();
            imageRun.addPicture(imageStream, XWPFDocument.PICTURE_TYPE_PNG, "logo_fstt.png", Units.toEMU(120), Units.toEMU(80));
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
        createParagraph(document, "Réunion de ..........................................");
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

}





