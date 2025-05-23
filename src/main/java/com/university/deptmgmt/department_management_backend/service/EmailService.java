package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.EnseignentEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void envoyerInvitation(List<EnseignentEntity> destinataires, String sujet, String contenu) {
        for (EnseignentEntity enseignant : destinataires) {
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
}
