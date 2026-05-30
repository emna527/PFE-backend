package com.energy.report.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendAnomalyAlert(String toEmail, String userName, 
                                  String zoneName, String description) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("⚠️ Alerte consommation — " + zoneName);
            message.setText(
                "Bonjour " + userName + ",\n\n" +
                "Une anomalie a été détectée dans votre zone : " + zoneName + "\n\n" +
                "Détail : " + description + "\n\n" +
                "Veuillez vérifier votre tableau de bord EnergyMonitor pour plus de détails.\n\n" +
                "Cordialement,\nL'équipe EnergyMonitor"
            );
            mailSender.send(message);
            System.out.println("Email envoyé à : " + toEmail);
        } catch (Exception e) {
            System.err.println("Erreur envoi email : " + e.getMessage());
        }
    }
}