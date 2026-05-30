package com.energy.user.controllers;

<<<<<<< HEAD
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
=======
import java.util.HashMap;
import java.util.List;
import java.util.Map;
>>>>>>> origin/main

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
<<<<<<< HEAD
import org.springframework.web.bind.annotation.*;
=======
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
>>>>>>> origin/main

import com.energy.user.DTO.UserDTO;
import com.energy.user.entity.User;
import com.energy.user.repository.UserRepository;
<<<<<<< HEAD
import com.energy.user.service.EmailService;
import com.energy.user.service.UserService;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/user")
public class UserController {

    private static final List<String> SITE_ADMIN_ROLES =
        Arrays.asList("ADMIN", "ADMIN_TUNISIE", "ADMIN_FRANCE", "ADMIN_AFRICA");

    private final UserService userService;

    @Autowired private UserRepository userRepository;
    @Autowired private EmailService   emailService;
=======
import com.energy.user.service.UserService;

@RestController
@CrossOrigin(origins="http://localhost:4200")
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    @Autowired
    private UserRepository userRepository;
>>>>>>> origin/main

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/acceuil")
<<<<<<< HEAD
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA','USER')")
=======
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER')")
>>>>>>> origin/main
    public ResponseEntity<String> accueil() {
        return ResponseEntity.ok("Microservice de gestion des utilisateurs - Accès authentifié requis");
    }

<<<<<<< HEAD
    @GetMapping("/me")
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA','USER')")
    public ResponseEntity<?> getMe(Authentication authentication) {
        try {
            String email = authentication.getName();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            return ResponseEntity.ok(userService.convertEntityToDTO(user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
=======
    // ✅ Création directe par l'admin → statut APPROVED immédiat
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
>>>>>>> origin/main
    public ResponseEntity<?> createUser(@RequestBody User user) {
        try {
            User savedUser = userService.createUser(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/all")
<<<<<<< HEAD
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
    public ResponseEntity<List<UserDTO>> getAllUsers(Authentication authentication) {
        try {
            if (isSiteAdmin(authentication)) {
                String siteName = getSiteNameFromAuth(authentication);
                return ResponseEntity.ok(userService.getUsersBySite(siteName));
            }
=======
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        try {
>>>>>>> origin/main
            return ResponseEntity.ok(userService.getAllUsers());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/pending")
<<<<<<< HEAD
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
    public ResponseEntity<List<UserDTO>> getPendingUsers(Authentication authentication) {
        if (isSiteAdmin(authentication)) {
            String siteName = getSiteNameFromAuth(authentication);
            return ResponseEntity.ok(userService.getPendingUsersBySite(siteName));
        }
=======
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<UserDTO>> getPendingUsers() {
>>>>>>> origin/main
        return ResponseEntity.ok(userService.getPendingUsers());
    }

    @PutMapping("/{id}/approve")
<<<<<<< HEAD
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
    public ResponseEntity<?> approveUser(@PathVariable Long id,
                                         @RequestBody Map<String, Object> body,
                                         Authentication authentication) {
=======
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> approveUser(@PathVariable Long id, @RequestBody Map<String, Object> body) {
>>>>>>> origin/main
        try {
            Long zoneId = body.get("zoneId") != null
                    ? Long.valueOf(body.get("zoneId").toString().replace(".0", ""))
                    : null;
<<<<<<< HEAD
            String siteName = body.get("siteName") != null
                    ? body.get("siteName").toString() : null;

            if (isSiteAdmin(authentication)) {
                String adminSite = getSiteNameFromAuth(authentication);
                User target = userService.getUserById(id)
                        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
                if (!adminSite.equals(target.getSiteName())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(createErrorResponse("Vous ne pouvez approuver que les utilisateurs de votre site."));
                }
                siteName = adminSite;
            }

=======
            String siteName = body.get("siteName") != null ? body.get("siteName").toString() : null;
>>>>>>> origin/main
            User user = userService.approveUser(id, zoneId, siteName);
            return ResponseEntity.ok(Map.of("message", "Utilisateur approuvé", "user", user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/reject")
<<<<<<< HEAD
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
    public ResponseEntity<?> rejectUser(@PathVariable Long id, Authentication authentication) {
        try {
            if (isSiteAdmin(authentication)) {
                String adminSite = getSiteNameFromAuth(authentication);
                User target = userService.getUserById(id)
                        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
                if (!adminSite.equals(target.getSiteName())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(createErrorResponse("Vous ne pouvez refuser que les utilisateurs de votre site."));
                }
            }
=======
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> rejectUser(@PathVariable Long id) {
        try {
>>>>>>> origin/main
            userService.rejectUser(id);
            return ResponseEntity.ok(Map.of("message", "Utilisateur refusé et supprimé"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
<<<<<<< HEAD
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
    public ResponseEntity<?> getUserById(@PathVariable Long id, Authentication authentication) {
        try {
            User user = userService.getUserById(id)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));
            if (isSiteAdmin(authentication)) {
                String adminSite = getSiteNameFromAuth(authentication);
                if (!adminSite.equals(user.getSiteName())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(createErrorResponse("Cet utilisateur n'appartient pas à votre site."));
                }
            }
            return ResponseEntity.ok(userService.convertEntityToDTO(user));
=======
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));
            UserDTO userDTO = userService.convertEntityToDTO(user);
            return ResponseEntity.ok(userDTO);
>>>>>>> origin/main
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
<<<<<<< HEAD
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA','USER')")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                        @RequestBody User updatedUser,
                                        Authentication authentication) {
        try {
            boolean isSubAdmin      = hasAuthority(authentication, "SUB_ADMIN");
            boolean isSiteAdminRole = isSiteAdmin(authentication);

            if (!isSubAdmin && !isSiteAdminRole) {
=======
    @PreAuthorize("hasAnyAuthority('ADMIN', 'USER')")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User updatedUser,
                                         Authentication authentication) {
        try {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ADMIN"));

            if (!isAdmin) {
>>>>>>> origin/main
                User existing = userService.getUserById(id)
                        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
                if (!existing.getEmail().equals(authentication.getName())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(createErrorResponse("Vous ne pouvez modifier que votre propre compte."));
                }
<<<<<<< HEAD
=======
                // USER → méthode sécurisée
>>>>>>> origin/main
                User user = userService.updateOwnProfile(id, updatedUser);
                return ResponseEntity.ok(userService.convertEntityToDTO(user));
            }

<<<<<<< HEAD
            if (isSiteAdminRole) {
                User existing = userService.getUserById(id)
                        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
                if (!getSiteNameFromAuth(authentication).equals(existing.getSiteName())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(createErrorResponse("Vous ne pouvez modifier que les utilisateurs de votre site."));
                }
            }

            User user = userService.updateUser(id, updatedUser);
            return ResponseEntity.ok(userService.convertEntityToDTO(user));
=======
            // ADMIN → méthode complète
            User user = userService.updateUser(id, updatedUser);
            return ResponseEntity.ok(userService.convertEntityToDTO(user));

>>>>>>> origin/main
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
<<<<<<< HEAD
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
=======
    @PreAuthorize("hasAuthority('ADMIN')")
>>>>>>> origin/main
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

<<<<<<< HEAD
    // ── Users par site (SUB_ADMIN) ────────────────────────────────
    @GetMapping("/by-site")
    @PreAuthorize("hasAuthority('SUB_ADMIN')")
    public ResponseEntity<List<UserDTO>> getUsersBySite(@RequestParam String siteName) {
        return ResponseEntity.ok(userService.getUsersBySite(siteName));
    }

    // ── Admins par site — appelé par reclamation-service ─────────
    @GetMapping("/admins-by-site")
    public ResponseEntity<List<UserDTO>> getAdminsBySite(@RequestParam String siteName) {
        List<UserDTO> admins = userService.getUsersBySite(siteName).stream()
            .filter(u -> SITE_ADMIN_ROLES.contains(u.getRole()))
            .collect(Collectors.toList());
        return ResponseEntity.ok(admins);
    }

    // ── Créer un admin (SUB_ADMIN) ────────────────────────────────
    @PostMapping("/create-admin")
    @PreAuthorize("hasAuthority('SUB_ADMIN')")
    public ResponseEntity<?> createAdmin(@RequestBody User user) {
        try {
            User saved = userService.createUser(user);
            return ResponseEntity.status(HttpStatus.CREATED)
                   .body(userService.convertEntityToDTO(saved));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // ── Notifier users par anomalie ───────────────────────────────
    @PostMapping("/notify-anomaly")
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
    public ResponseEntity<?> notifyAnomaly(@RequestBody Map<String, Object> body) {
        try {
            String siteName = body.get("siteName").toString();
            String areaName = body.get("areaName") != null ? body.get("areaName").toString() : "";
            Long zoneId     = body.get("zoneId") != null
                              ? Long.valueOf(body.get("zoneId").toString().replace(".0", "")) : null;

            @SuppressWarnings("unchecked")
            List<String> anomalies = (List<String>) body.get("anomalies");

            List<User> targets = zoneId != null
                ? userRepository.findByZoneIdAndStatus(zoneId, "APPROVED")
                : userRepository.findBySiteNameAndStatus(siteName, "APPROVED");

            targets.stream()
                .filter(u -> "USER".equals(u.getRole()))
                .forEach(u -> emailService.sendAnomalyAlert(
                    u.getEmail(), u.getNomComplet(),
                    siteName, areaName, anomalies
                ));

            return ResponseEntity.ok(Map.of("notified", targets.size()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // ── Notifier admin quand réclamation soumise ──────────────────
    @PostMapping("/notify-reclamation")
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA','USER')")
    public ResponseEntity<?> notifyReclamation(@RequestBody Map<String, Object> body,
                                                Authentication authentication) {
        try {
            String siteName    = body.get("siteName") != null ? body.get("siteName").toString() : "";
            String type        = body.get("type")     != null ? body.get("type").toString()     : "AUTRE";
            String description = body.get("description").toString();

            User sender = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User non trouvé"));

            List<User> admins = userRepository.findBySiteName(siteName).stream()
                .filter(u -> userService.isSiteAdminRole(u.getRole()))
                .collect(Collectors.toList());

            admins.forEach(admin -> emailService.sendReclamationNotification(
                admin.getEmail(), admin.getNomComplet(),
                sender.getNomComplet(), sender.getEmail(),
                siteName, type, description
            ));

            return ResponseEntity.ok(Map.of("notified", admins.size()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // ── Helpers ───────────────────────────────────────────────────
    private boolean isSiteAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> SITE_ADMIN_ROLES.contains(a.getAuthority()));
    }

    private boolean hasAuthority(Authentication auth, String authority) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(authority));
    }

    private String getSiteNameFromAuth(Authentication authentication) {
        String email = authentication.getName();
        User admin = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Admin introuvable"));
        if (admin.getSiteName() == null || admin.getSiteName().isBlank()) {
            throw new RuntimeException("Site non configuré pour cet administrateur.");
        }
        return admin.getSiteName();
    }

=======
>>>>>>> origin/main
    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", message);
        return errorResponse;
    }
<<<<<<< HEAD
}
=======
}
>>>>>>> origin/main
