package com.university.deptmgmt.department_management_backend.service;
import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.university.deptmgmt.department_management_backend.model.EnseignantEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
/*
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void envoyerInvitation(List<EnseignantEntity> destinataires, String sujet, String contenu) {
        for (EnseignantEntity enseignant : destinataires) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(enseignant.getEmail());
                message.setSubject(sujet);
                message.setText(contenu);
                mailSender.send(message);
            } catch (MailException e) {
                // Log l'erreur mais continuer avec les autres
                System.err.println("Erreur lors de l'envoi à " + enseignant.getEmail() + " : " + e.getMessage());
            }
        }
    }
*/

@Service
public class EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    public void envoyerInvitation(List<EnseignantEntity> destinataires, String sujet, String contenu) {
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

                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(enseignant.getEmail());
                message.setSubject(sujet);
                message.setText(contenu);
                mailSender.send(message);

                logger.info("Email envoyé avec succès à: {}", enseignant.getEmail());
            } catch (MailException e) {
                logger.error("Erreur lors de l'envoi à " + enseignant.getEmail(), e);
            }
        }
    }
}






