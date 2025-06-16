package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    public void envoyerInvitation(List<EnseignantEntity> destinataires, String sujet, String contenuHtml) {
        if (destinataires == null || destinataires.isEmpty()) {
            logger.warn("Aucun destinataire spécifié pour l'envoi d'email");
            return;
        }

        for (EnseignantEntity enseignant : destinataires) {
            try {
                if (enseignant.getEmail() == null || enseignant.getEmail().trim().isEmpty()) {
                    logger.warn("Email vide pour l'enseignant ID: {}", enseignant.getIdEnseignent());
                    continue;
                }

                MimeMessage message = mailSender.createMimeMessage();
                // true = multipart message
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                helper.setTo(enseignant.getEmail());
                helper.setSubject(sujet);
                helper.setText(contenuHtml, true); // HTML = true

                // Ajouter l'image embarquée depuis resources/static/images/logo_fstt.png
                ClassPathResource logoImage = new ClassPathResource("static/images/logo_fstt.png");
                helper.addInline("logoFst", logoImage);

                mailSender.send(message);

                logger.info("Email HTML envoyé avec succès à: {}", enseignant.getEmail());
            } catch (MailException | MessagingException e) {
                logger.error("Erreur lors de l'envoi à " + enseignant.getEmail(), e);
            }
        }
    }
}
