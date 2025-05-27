package com.university.deptmgmt.department_management_backend.controller;

import com.university.deptmgmt.department_management_backend.dto.ForgotPasswordRequest;
import com.university.deptmgmt.department_management_backend.model.Token;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.service.TokenService;
import com.university.deptmgmt.department_management_backend.service.UserService;
import jakarta.mail.MessagingException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/token")
public class TokenController {

    private final TokenService tokenService;
    private final UserService userService;

    public TokenController(TokenService tokenService, UserService userService) {
        this.tokenService = tokenService;
        this.userService = userService;
    }

    // Endpoint to handle forgot password requests
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        try {
            Optional<User> userOptional = userService.findByEmail(request.getEmail());
            if (userOptional.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found with email: " + request.getEmail());
            }

            User user = userOptional.get();

            // Generate reset token
            String resetTokenString = UUID.randomUUID().toString();

            Token resetToken = new Token();
            resetToken.setResetToken(resetTokenString);
            resetToken.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
            resetToken.setUser(user);
            resetToken.setLoggedOut(false);

            tokenService.save(resetToken);

            // Here you would call your email sending logic, e.g.:
            // emailService.sendResetPasswordEmail(user.getEmail(), resetTokenString);

            return ResponseEntity.ok("Reset password instructions sent to email");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    // You can add endpoints like verify reset token, reset password, etc. here
}
