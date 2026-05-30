package com.energy.user.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.energy.user.DTO.UserDTO;
import com.energy.user.entity.User;
import com.energy.user.repository.UserRepository;

@Service
@Transactional
public class UserService {

    // Rôles admin de site — chacun est lié à un site physique
    private static final List<String> SITE_ADMIN_ROLES =
        Arrays.asList("ADMIN", "ADMIN_TUNISIE", "ADMIN_FRANCE", "ADMIN_AFRICA");

    private final UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {
        if (userRepository.existsByNomComplet(user.getNomComplet())) {
            throw new RuntimeException("Un utilisateur avec ce nom d'utilisateur existe déjà");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Un utilisateur avec cet email existe déjà");
        }
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }
        // SUB_ADMIN : aucun site ni zone
        if ("SUB_ADMIN".equals(user.getRole())) {
            user.setZoneId(null);
            user.setSiteName(null);
        }
        // Admin de site : pas de zone, garde son siteName fixe
        else if (SITE_ADMIN_ROLES.contains(user.getRole())) {
            user.setZoneId(null);
        }
        user.setStatus("APPROVED");
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    // SUB_ADMIN voit tout
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    // Admin de site voit uniquement son site
    public List<UserDTO> getUsersBySite(String siteName) {
        return userRepository.findBySiteName(siteName).stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    public List<UserDTO> getPendingUsers() {
        return userRepository.findByStatus("PENDING").stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    public List<UserDTO> getPendingUsersBySite(String siteName) {
        return userRepository.findBySiteNameAndStatus(siteName, "PENDING").stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    public User approveUser(Long id, Long zoneId, String siteName) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        user.setStatus("APPROVED");
        user.setZoneId(zoneId);
        user.setSiteName(siteName);
        return userRepository.save(user);
    }

    
    
    public void rejectUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        userRepository.delete(user);
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));

        if (userDetails.getNomComplet() != null && !userDetails.getNomComplet().isEmpty())
            user.setNomComplet(userDetails.getNomComplet());

        if (userDetails.getEmail() != null && !userDetails.getEmail().isEmpty()) {
            if (!user.getEmail().equals(userDetails.getEmail())) {
                if (userRepository.existsByEmail(userDetails.getEmail()))
                    throw new RuntimeException("Un utilisateur avec cet email existe déjà");
            }
            user.setEmail(userDetails.getEmail());
        }

        if (userDetails.getRole() != null && !userDetails.getRole().isEmpty()) {
            user.setRole(userDetails.getRole());
            if ("SUB_ADMIN".equals(userDetails.getRole())) {
                user.setZoneId(null);
                user.setSiteName(null);
            } else if (SITE_ADMIN_ROLES.contains(userDetails.getRole())) {
                user.setZoneId(null);
                if (userDetails.getSiteName() != null) user.setSiteName(userDetails.getSiteName());
            } else {
                if (userDetails.getZoneId()   != null) user.setZoneId(userDetails.getZoneId());
                if (userDetails.getSiteName() != null) user.setSiteName(userDetails.getSiteName());
            }
        }

        if (userDetails.getTel()      != null && !userDetails.getTel().isEmpty())
            user.setTel(userDetails.getTel());
        if (userDetails.getTelegram() != null && !userDetails.getTelegram().isEmpty())
            user.setTelegram(userDetails.getTelegram());

        return userRepository.save(user);
    }

    public User updateOwnProfile(Long id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID : " + id));

        if (userDetails.getNomComplet() != null && !userDetails.getNomComplet().isEmpty())
            user.setNomComplet(userDetails.getNomComplet());

        if (userDetails.getEmail() != null && !userDetails.getEmail().isEmpty()) {
            if (!user.getEmail().equals(userDetails.getEmail())) {
                if (userRepository.existsByEmail(userDetails.getEmail()))
                    throw new RuntimeException("Un utilisateur avec cet email existe déjà");
            }
            user.setEmail(userDetails.getEmail());
        }

        if (userDetails.getTel()      != null && !userDetails.getTel().isEmpty())
            user.setTel(userDetails.getTel());
        if (userDetails.getTelegram() != null && !userDetails.getTelegram().isEmpty())
            user.setTelegram(userDetails.getTelegram());

        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id))
            throw new RuntimeException("Utilisateur non trouvé avec l'ID : " + id);
        userRepository.deleteById(id);
    }

    public List<User> getUserBynomComplet(String nomComplet) {
        return userRepository.findByNomComplet(nomComplet);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public Optional<User> authenticate(String email, String password) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (passwordEncoder.matches(password, user.getPassword()))
                return Optional.of(user);
        }
        return Optional.empty();
    }

    public boolean isSiteAdminRole(String role) {
        return SITE_ADMIN_ROLES.contains(role);
    }

    public UserDTO convertEntityToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .nomComplet(user.getNomComplet())
                .email(user.getEmail())
                .role(user.getRole())
                .tel(user.getTel())
                .zoneId(user.getZoneId())
                .siteName(user.getSiteName())
                .telegram(user.getTelegram())
                .areaName(user.getAreaName())
                .build();
    }
}