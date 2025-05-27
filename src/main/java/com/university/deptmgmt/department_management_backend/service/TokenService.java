package com.university.deptmgmt.department_management_backend.service;

import com.university.deptmgmt.department_management_backend.model.Token;
import com.university.deptmgmt.department_management_backend.repository.TokenRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TokenService {

    private final TokenRepository tokenRepository;

    public TokenService(TokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    // Save or update a token
    public Token save(Token token) {
        return tokenRepository.save(token);
    }

    // Find token by reset token string
    public Optional<Token> findByResetToken(String resetToken) {
        return tokenRepository.findByResetToken(resetToken);
    }

    // Find tokens by user id that are not logged out
    public List<Token> findActiveTokensByUserId(Integer userId) {
        return tokenRepository.findAllAccessTokensByUser(userId);
    }
    public void delete(Token token) {
        tokenRepository.delete(token);
    }

}
