package com.energy.user.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async
    public void sendResetCode(String to, String code) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(fromEmail);
        msg.setTo(to);
        msg.setSubject("Réinitialisation de votre mot de passe");
        msg.setText(
            "Bonjour,\n\n" +
            "Votre code de réinitialisation est : " + code + "\n\n" +
            "Ce code est valable 10 minutes.\n\n" +
            "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.\n\n" +
            "Cordialement,\nL'équipe Energy Platform"
        );
        mailSender.send(msg);
    }
    
    // ── Alerte consommation anormale → User ───────────────────────
    @Async
    public void sendAnomalyAlert(String to, String nomComplet,
                                  String siteName, String areaName,
                                  java.util.List<String> anomalies) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(fromEmail);
        msg.setTo(to);
        msg.setSubject("⚠️ Alerte consommation — " + areaName + " (" + siteName + ")");

        StringBuilder body = new StringBuilder();
        body.append("Bonjour ").append(nomComplet).append(",\n\n");
        body.append("Des anomalies de consommation ont été détectées dans votre zone :\n\n");
        body.append("📍 Site  : ").append(siteName).append("\n");
        body.append("🏢 Zone  : ").append(areaName).append("\n\n");
        body.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        for (int i = 0; i < anomalies.size(); i++) {
            body.append(i + 1).append(". ").append(anomalies.get(i)).append("\n");
        }
        body.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        body.append("Veuillez vous connecter à EnergyMS pour consulter les détails\n");
        body.append("et envoyer une réclamation si nécessaire.\n\n");
        body.append("Cordialement,\nL'équipe Energy Platform");

        msg.setText(body.toString());
        mailSender.send(msg);
    }

    // ── Notification admin quand une réclamation est reçue ────────
    @Async
    public void sendReclamationNotification(String adminEmail, String adminNom,
                                             String userNom, String userEmail,
                                             String siteName, String type,
                                             String description) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(fromEmail);
        msg.setTo(adminEmail);
        msg.setSubject("📢 Nouvelle réclamation — " + siteName);

        String body =
            "Bonjour " + adminNom + ",\n\n" +
            "Une nouvelle réclamation a été soumise sur EnergyMS.\n\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
            "👤 Utilisateur : " + userNom + " (" + userEmail + ")\n" +
            "📍 Site        : " + siteName + "\n" +
            "🏷️  Type        : " + type + "\n" +
            "📝 Description :\n" + description + "\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
            "Connectez-vous à EnergyMS pour traiter cette réclamation.\n\n" +
            "Cordialement,\nL'équipe Energy Platform";

        msg.setText(body);
        mailSender.send(msg);
    }
}