package com.energy.report.service;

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

    // ── Email à l'admin quand une réclamation est soumise ─────────
    @Async
    public void notifyAdminNewReclamation(String adminEmail, String adminNom,
                                          String userNom, String userEmail,
                                          String siteName, String zoneName,
                                          String type, String description) {
        try {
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
                "🏢 Zone        : " + (zoneName != null ? zoneName : "—") + "\n" +
                "🏷️  Type        : " + type + "\n\n" +
                "📝 Description :\n" + description + "\n" +
                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
                "Connectez-vous à EnergyMS pour traiter cette réclamation.\n\n" +
                "Cordialement,\nL'équipe Energy Platform";

            msg.setText(body);
            mailSender.send(msg);
            System.out.println("[EmailService] Notification envoyée à " + adminEmail);
        } catch (Exception e) {
            System.err.println("[EmailService] Erreur envoi email admin: " + e.getMessage());
        }
    }

    // ── Email au user quand sa réclamation est résolue/rejetée ────
    @Async
    public void notifyUserReclamationResolved(String userEmail, String userNom,
                                               String status, String adminNote,
                                               String siteName) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromEmail);
            msg.setTo(userEmail);

            boolean resolved = "RESOLUE".equals(status);
            msg.setSubject(resolved
                ? "✅ Votre réclamation a été résolue — " + siteName
                : "❌ Votre réclamation a été rejetée — " + siteName);

            String body =
                "Bonjour " + userNom + ",\n\n" +
                (resolved
                    ? "Bonne nouvelle ! Votre réclamation concernant le site " + siteName + " a été résolue.\n\n"
                    : "Votre réclamation concernant le site " + siteName + " a été rejetée.\n\n") +
                (adminNote != null && !adminNote.isBlank()
                    ? "📝 Note de l'administrateur :\n" + adminNote + "\n\n"
                    : "") +
                "Cordialement,\nL'équipe Energy Platform";

            msg.setText(body);
            mailSender.send(msg);
        } catch (Exception e) {
            System.err.println("[EmailService] Erreur envoi email user: " + e.getMessage());
        }
    }

}
