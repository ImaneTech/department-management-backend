package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.dto.ForgotPasswordRequest;
import com.university.deptmgmt.department_management_backend.dto.ResetPasswordRequest;
import com.university.deptmgmt.department_management_backend.model.AuthenticationResponse;
import com.university.deptmgmt.department_management_backend.model.Token;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.service.AuthenticationService;
import com.university.deptmgmt.department_management_backend.service.UserService;
import com.university.deptmgmt.department_management_backend.payload.MessageResponse;
import com.university.deptmgmt.department_management_backend.service.TokenService;
import org.springframework.mail.SimpleMailMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
public class AuthenticationController {

    private final AuthenticationService authService;
    private final UserService userService;
    private final TokenService tokenService;
    private final JavaMailSender mailSender;

    @Autowired
    public AuthenticationController(AuthenticationService authService, UserService userService, TokenService tokenService, JavaMailSender mailSender) {
        this.authService = authService;
        this.userService = userService;
        this.tokenService = tokenService;
        this.mailSender = mailSender;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@RequestBody User request) {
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
    public ResponseEntity<?> verifyCode(@RequestParam String email, @RequestParam String code) {
        return authService.verifyCode(email, code);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        try {
            User user = userService.findByEmail(request.getEmail())
                    .orElseThrow(() -> new UsernameNotFoundException("User not found"));

            String resetTokenString = generateResetToken();

            Token resetToken = new Token();
            resetToken.setResetToken(resetTokenString);
            resetToken.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
            resetToken.setUser(user);
            resetToken.setLoggedOut(false);

            tokenService.save(resetToken);

            sendResetEmail(user.getEmail(), resetTokenString);

            return ResponseEntity.ok().body(new MessageResponse("Reset password instructions sent to email"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    private String generateResetToken() {
        return UUID.randomUUID().toString();
    }

    private void sendResetEmail(String email, String token) {
        String resetUrl = "http://localhost:3000/reset-password?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Password Reset Request");
        message.setText("Hello,\n\n"
                + "You requested to reset your password. Please click the link below to reset it:\n"
                + resetUrl + "\n\n"
                + "This link will expire in 1 hour.\n\n"
                + "If you did not request a password reset, please ignore this email.\n\n"
                + "Best regards,\n"
                + "University Dept Management Team");

        mailSender.send(message);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            String token = request.getToken();
            String newPassword = request.getNewPassword();

            Token resetToken = tokenService.findByResetToken(token)
                    .orElseThrow(() -> new RuntimeException("Invalid or expired token"));

            if (resetToken.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
                return ResponseEntity.badRequest().body(new MessageResponse("Reset token has expired"));
            }

            User user = resetToken.getUser();

            // Update the user's password
            userService.updatePassword(user, newPassword);

            // Optionally, delete the token after successful reset
            tokenService.delete(resetToken);

            return ResponseEntity.ok(new MessageResponse("Password has been successfully reset"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: " + e.getMessage()));
        }
    }
}
