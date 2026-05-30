package com.energy.user.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

<<<<<<< HEAD
import org.springframework.beans.factory.annotation.Value;
=======
import org.springframework.beans.factory.annotation.Value; // ✅ ajouté
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
>>>>>>> origin/main
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.energy.user.DTO.PasswordResetDTO.ApiResponse;
import com.energy.user.DTO.PasswordResetDTO.ResetPasswordRequest;
import com.energy.user.DTO.PasswordResetDTO.SendCodeRequest;
import com.energy.user.DTO.PasswordResetDTO.VerifyCodeRequest;
import com.energy.user.entity.PasswordResetToken;
import com.energy.user.entity.User;
import com.energy.user.repository.PasswordResetTokenRepository;
import com.energy.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepo;
<<<<<<< HEAD
    private final EmailService                 emailService;
    private final PasswordEncoder              passwordEncoder;
    private final UserRepository               userRepository;

=======
    private final JavaMailSender               mailSender;
    private final PasswordEncoder              passwordEncoder;
    private final UserRepository               userRepository;

    @Value("${spring.mail.username}")
    private String fromEmail;

>>>>>>> origin/main
    private static final int OTP_TTL_MINUTES = 10;

    public ApiResponse sendCode(SendCodeRequest req) {
        String email = req.getEmail();

        if (!userRepository.existsByEmail(email)) {
            return new ApiResponse(false, "Cet email n'existe pas.");
        }

        tokenRepo.deleteAllByEmail(email);

        String code = generateCode();

        PasswordResetToken token = new PasswordResetToken();
        token.setEmail(email);
        token.setCode(code);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(OTP_TTL_MINUTES));
        tokenRepo.save(token);

<<<<<<< HEAD
        emailService.sendResetCode(email, code); // ← async, n'attend pas
=======
        sendEmail(email, code);
>>>>>>> origin/main

        return new ApiResponse(true, "Code envoyé à " + email);
    }

<<<<<<< HEAD
=======
    //Vérifier le code
>>>>>>> origin/main
    public ApiResponse verifyCode(VerifyCodeRequest req) {
        findValidToken(req.getEmail(), req.getCode());
        return new ApiResponse(true, "Code valide.");
    }

<<<<<<< HEAD
=======
    //Réinitialiser le mot de passe
>>>>>>> origin/main
    public ApiResponse resetPassword(ResetPasswordRequest req) {
        if (!req.getNewPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("Les mots de passe ne correspondent pas.");
        }

        PasswordResetToken token = findValidToken(req.getEmail(), req.getCode());

        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);

        token.setUsed(true);
        tokenRepo.save(token);

        return new ApiResponse(true, "Mot de passe modifié avec succès.");
    }

    private PasswordResetToken findValidToken(String email, String code) {
        PasswordResetToken token = tokenRepo
                .findTopByEmailAndUsedFalseOrderByExpiresAtDesc(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Aucun code en attente pour cet email."));

        if (token.isExpired()) {
            throw new IllegalArgumentException(
                    "Le code a expiré. Veuillez en demander un nouveau.");
        }
        if (!token.getCode().equals(code)) {
            throw new IllegalArgumentException("Code incorrect.");
        }
        return token;
    }

    private String generateCode() {
        SecureRandom rng = new SecureRandom();
        return String.format("%06d", rng.nextInt(1_000_000));
    }
<<<<<<< HEAD
=======

    private void sendEmail(String to, String code) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(fromEmail); // ✅ lu depuis application.properties
        msg.setTo(to);
        msg.setSubject("Réinitialisation de votre mot de passe");
        msg.setText(
            "Bonjour,\n\n" +
            "Votre code de réinitialisation est : " + code + "\n\n" +
            "Ce code est valable " + OTP_TTL_MINUTES + " minutes.\n\n" +
            "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.\n\n" +
            "Cordialement,\nL'équipe Energy Platform"
        );
        mailSender.send(msg);
    }
>>>>>>> origin/main
}