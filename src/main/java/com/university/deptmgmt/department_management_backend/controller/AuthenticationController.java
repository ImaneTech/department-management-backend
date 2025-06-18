package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.dto.CreateUserRequest;
import com.university.deptmgmt.department_management_backend.dto.ForgotPasswordRequest;
import com.university.deptmgmt.department_management_backend.dto.ResetPasswordRequest;
import com.university.deptmgmt.department_management_backend.dto.UserResponse;
import com.university.deptmgmt.department_management_backend.model.AuthenticationResponse;
import com.university.deptmgmt.department_management_backend.model.Token;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.repository.UserRepository;
import com.university.deptmgmt.department_management_backend.service.AuthenticationService;
import com.university.deptmgmt.department_management_backend.service.UserService;
import com.university.deptmgmt.department_management_backend.payload.MessageResponse;
import com.university.deptmgmt.department_management_backend.service.TokenService;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
public class AuthenticationController {

    private final AuthenticationService authService;
    private final UserService userService;
    private final TokenService tokenService;
    private final JavaMailSender mailSender;
    private final UserRepository userRepository;

    @Autowired
    public AuthenticationController(AuthenticationService authService, UserService userService, TokenService tokenService, JavaMailSender mailSender,UserRepository userRepository ) {
        this.authService = authService;
        this.userService = userService;
        this.tokenService = tokenService;
        this.mailSender = mailSender;
        this.userRepository=userRepository;
    }


    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@RequestBody CreateUserRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody User request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }

    @PostMapping("/refresh_token")
    public ResponseEntity<?> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        return authService.refreshToken(request, response);
    }
    @PostMapping("/verify-code")
    public ResponseEntity<Map<String, String>> verifyCode(@RequestParam String email, @RequestParam String code) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Map<String, String> response = new HashMap<>();

        if (user.isVerified()) {
            response.put("message", "L'utilisateur est déjà vérifié");
            return ResponseEntity.badRequest().body(response);
        }

        if (user.getVerificationCode() != null &&
                user.getVerificationCode().equals(code) &&
                user.getCodeExpiration() != null &&
                user.getCodeExpiration().isAfter(LocalDateTime.now())) {

            user.setVerified(true);
            user.setVerificationCode(null);
            user.setCodeExpiration(null);
            userRepository.save(user);

            response.put("message", "Vérification réussie");
            return ResponseEntity.ok(response);
        } else {
            response.put("message", "Code invalide ou expiré");
            return ResponseEntity.badRequest().body(response);
        }
    }



    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        try {
            User user = userService.findByEmail(request.getEmail())
                    .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

            String resetTokenString = generateResetToken();

            Token resetToken = new Token();
            resetToken.setResetToken(resetTokenString);
            resetToken.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
            resetToken.setUser(user);
            resetToken.setLoggedOut(false);

            tokenService.save(resetToken);

            authService.sendResetEmail(user.getEmail(), resetTokenString);

            return ResponseEntity.ok().body(new MessageResponse("Instructions de réinitialisation du mot de passe envoyées par e-mail"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Erreur : " + e.getMessage()));
        }
    }

    private String generateResetToken() {
        return UUID.randomUUID().toString();
    }


    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            String token = request.getToken();
            String newPassword = request.getNewPassword();

            Token resetToken = tokenService.findByResetToken(token)
                    .orElseThrow(() -> new RuntimeException("Jeton invalide ou expiré"));

            if (resetToken.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Le jeton de réinitialisation a expiré"));
            }

            User user = resetToken.getUser();

            // Update the user's password
            userService.updatePassword(user, newPassword);

            // Optionally, delete the token after successful reset
            tokenService.delete(resetToken);

            return ResponseEntity.ok(new MessageResponse("Le mot de passe a été réinitialisé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Erreur : " + e.getMessage()));
        }
    }



    @GetMapping("/me")
    public ResponseEntity<UserResponse> getUserProfile(Principal principal) {
        return ResponseEntity.ok(userService.getUserProfile(principal.getName()));
    }


}
