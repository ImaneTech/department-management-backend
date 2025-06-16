package com.university.deptmgmt.department_management_backend.service;


import com.university.deptmgmt.department_management_backend.model.AuthenticationResponse;
import com.university.deptmgmt.department_management_backend.model.Departement;
import com.university.deptmgmt.department_management_backend.model.Token;
import com.university.deptmgmt.department_management_backend.model.User;
import com.university.deptmgmt.department_management_backend.repository.DepartementRepository;
import com.university.deptmgmt.department_management_backend.repository.TokenRepository;
import com.university.deptmgmt.department_management_backend.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class AuthenticationService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;

    private final TokenRepository tokenRepository;
    private final DepartementRepository departementRepository;

    private final AuthenticationManager authenticationManager;

    public AuthenticationService(UserRepository repository,
                                 PasswordEncoder passwordEncoder,
                                 JwtService jwtService,
                                 TokenRepository tokenRepository,
                                 AuthenticationManager authenticationManager,
                                 JavaMailSender mailSender, DepartementRepository departementRepository) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenRepository = tokenRepository;
        this.authenticationManager = authenticationManager;
        this.mailSender = mailSender;
        this.departementRepository = departementRepository;
    }
    public AuthenticationResponse register(User request) {
        System.out.println("---- Début de la méthode register() ----");
        System.out.println("Requête reçue :");
        System.out.println("Nom : " + request.getLastName());
        System.out.println("Prénom : " + request.getFirstName());
        System.out.println("Email : " + request.getEmail());
        System.out.println("Mot de passe : " + request.getPassword());

        if (request.getDepartement() == null) {
            System.out.println("Departement est null !");
        } else {
            System.out.println("Departement reçu : " + request.getDepartement());
            System.out.println("ID du departement : " + request.getDepartement().getId());
        }

        if (repository.findByEmail(request.getEmail()).isPresent()) {
            return new AuthenticationResponse(null, null, "User already exists");
        }

        if (request.getDepartement() == null || request.getDepartement().getId() == null) {
            return new AuthenticationResponse(null, null, "Department is required");
        }

        Departement dept = departementRepository.findById(request.getDepartement().getId())
                .orElseThrow(() -> new RuntimeException("Invalid department ID"));

        System.out.println("Département trouvé en base : " + dept.getName());

        // Create and populate user
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setDepartement(dept); // ✅ Set managed department

        // Verification code
        String verificationCode = generateVerificationCode();
        user.setVerificationCode(verificationCode);
        user.setCodeExpiration(LocalDateTime.now().plusMinutes(15));
        user.setVerified(false);

        repository.save(user);
        sendVerificationCodeEmail(user.getEmail(), verificationCode);

        return new AuthenticationResponse(null, null, "User registered successfully. Please verify your email.");
    }


    public AuthenticationResponse authenticate(User request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        User user = repository.findByEmail(request.getUsername()).orElseThrow();
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        revokeAllTokenByUser(user);
        saveUserToken(accessToken, refreshToken, user);

        return new AuthenticationResponse(accessToken, refreshToken, "User login was successful");

    }
    private void revokeAllTokenByUser(User user) {
        List<Token> validTokens = tokenRepository.findAllAccessTokensByUser(user.getId());
        if(validTokens.isEmpty()) {
            return;
        }

        validTokens.forEach(t-> {
            t.setLoggedOut(true);
        });

        tokenRepository.saveAll(validTokens);
    }
    private void saveUserToken(String accessToken, String refreshToken, User user) {
        Token token = new Token();
        token.setAccessToken(accessToken);
        token.setRefreshToken(refreshToken);
        token.setLoggedOut(false);
        token.setUser(user);
        tokenRepository.save(token);
    }

    public ResponseEntity refreshToken(
            HttpServletRequest request,
            HttpServletResponse response) {
        // extract the token from authorization header
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            return new ResponseEntity(HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);

        // extract username from token
        String email = jwtService.extractEmail(token);

        // check if the user exist in database
        User user = repository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("No user found"));

        // check if the token is valid
        if(jwtService.isValidRefreshToken(token, user)) {
            // generate access token
            String accessToken = jwtService.generateAccessToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);

            revokeAllTokenByUser(user);
            saveUserToken(accessToken, refreshToken, user);

            return new ResponseEntity(new AuthenticationResponse(accessToken, refreshToken, "New token generated"), HttpStatus.OK);
        }

        return new ResponseEntity(HttpStatus.UNAUTHORIZED);

    }


    public ResponseEntity<String> verifyCode(String email, String code) {
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.isVerified()) {
            return ResponseEntity.badRequest().body("User already verified");
        }

        if (user.getVerificationCode() != null &&
                user.getVerificationCode().equals(code) &&
                user.getCodeExpiration() != null &&
                user.getCodeExpiration().isAfter(LocalDateTime.now())) {

            user.setVerified(true);
            user.setVerificationCode(null);
            user.setCodeExpiration(null);
            repository.save(user);

            return ResponseEntity.ok("Verification successful");
        } else {
            return ResponseEntity.badRequest().body("Invalid or expired code");
        }
    }


    public String generateVerificationCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }


    public void sendVerificationCodeEmail(String toEmail, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Votre code de vérification");
        message.setText(
                "Bonjour,\n\n" +
                        "Voici votre code de vérification : " + code + "\n\n" +
                        "⏳ Ce code est valable pendant 10 minutes. Veuillez ne pas le partager avec d'autres personnes.\n\n" +
                        "Si vous n'avez pas initié cette demande, vous pouvez ignorer cet e-mail en toute sécurité.\n\n" +
                        "Cordialement,\n" 
        );
        System.out.println("Code d'envoi email exécuté");
        mailSender.send(message);
    }


    public void sendResetEmail(String toEmail, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        String subject = "Demande de réinitialisation de mot de passe";
        String resetUrl = "http://localhost:3000/reset-password?token=" + token;
        message.setSubject(subject);
        message.setText( "Vous avez demandé à réinitialiser votre mot de passe. Veuillez cliquer sur le lien ci-dessous pour procéder à la réinitialisation :\n\n" + resetUrl +
                "\n\n⚠️ Ce lien est valable pendant 1 heure. Passé ce délai, vous devrez effectuer une nouvelle demande.\n\n" +
                "Si vous n'êtes pas à l'origine de cette demande, vous pouvez ignorer cet e-mail en toute sécurité.");
        System.out.println("Code d'envoi email exécuté");
        mailSender.send(message);
    }


}
