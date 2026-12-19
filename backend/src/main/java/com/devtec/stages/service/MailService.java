
package com.devtec.stages.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private static final Logger log =
            LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String adresseExpediteur;

    // Injection de JavaMailSender
    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // ================================================================
    // MÉTHODE GÉNÉRALE D'ENVOI
    // ================================================================

    public void envoyer(
            String destinataire,
            String sujet,
            String corps) {

        if (destinataire == null || destinataire.isBlank()) {
            throw new IllegalArgumentException(
                    "L'adresse email du destinataire est obligatoire."
            );
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(adresseExpediteur);
        message.setTo(destinataire);
        message.setSubject(sujet);
        message.setText(corps);

        // Envoi réel de l'email avec Gmail SMTP
        mailSender.send(message);

        log.info("Email envoyé avec succès à {}", destinataire);
    }

    // ================================================================
    // EMAIL D'ACCEPTATION
    // ================================================================

    public void envoyerAcceptation(
            String email,
            String prenom,
            String titreProjet) {

        String sujet =
                "DevTec — Votre candidature est acceptée";

        String corps =
                "Bonjour " + prenom + ",\n\n"
                + "Nous avons le plaisir de vous informer "
                + "que votre candidature au projet « "
                + titreProjet
                + " » a été retenue.\n\n"
                + "Le service RH vous contactera pour "
                + "la convention de stage.\n\n"
                + "Cordialement,\n"
                + "L'équipe DevTec";

        envoyer(email, sujet, corps);
    }

    // ================================================================
    // EMAIL DE REFUS
    // ================================================================

    public void envoyerRefus(
            String email,
            String prenom,
            String titreProjet) {

        String sujet =
                "DevTec — Réponse à votre candidature";

        String corps =
                "Bonjour " + prenom + ",\n\n"
                + "Nous vous remercions pour votre candidature "
                + "au projet « " + titreProjet + " ».\n\n"
                + "Après étude de votre dossier, nous sommes "
                + "désolés de vous informer que votre candidature "
                + "n'a pas été retenue.\n\n"
                + "Nous vous souhaitons beaucoup de réussite "
                + "dans vos prochaines démarches.\n\n"
                + "Cordialement,\n"
                + "L'équipe DevTec";

        envoyer(email, sujet, corps);
    }
}
