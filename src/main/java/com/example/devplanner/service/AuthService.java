package com.example.devplanner.service;

import com.example.devplanner.DTO.UserInfoDTO;
import com.example.devplanner.DTO.UserLoginRequestDTO;
import com.example.devplanner.DTO.UserLoginResponseDTO;
import com.example.devplanner.DTO.UserRegistrationRequestDTO;
import com.example.devplanner.entity.RevokedTokenEntity;
import com.example.devplanner.entity.UserEntity;
import com.example.devplanner.exception.ApplicationException;
import com.example.devplanner.exception.ErrorCode;
import com.example.devplanner.repository.RevokedTokenRepository;
import com.example.devplanner.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {
    private static final String REGISTRATION_SUCCESS = "Account created successfully";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RevokedTokenRepository revokedTokenRepository;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       RevokedTokenRepository revokedTokenRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.revokedTokenRepository = revokedTokenRepository;
    }

    @Transactional
    public String registerUser(UserRegistrationRequestDTO request) {

        String email = normalizeEmail(request.getEmail());

        if(userRepository.existsByEmailIgnoreCase(email)) {
            throw new ApplicationException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        UserEntity user = new UserEntity();

        user.setEmail(email);
        user.setFullName(request.getFullName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new ApplicationException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

//        Logic to trigger registration success email

        return REGISTRATION_SUCCESS;
    }

    public UserLoginResponseDTO login(UserLoginRequestDTO request) {

        String email = normalizeEmail(request.getEmail());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword())
        );

        UserEntity user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ApplicationException(ErrorCode.INVALID_CREDENTIALS));

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        String accessToken = jwtService.generateToken(user.getId());

        UserLoginResponseDTO response = new UserLoginResponseDTO();
        response.setTokenType("Bearer");
        response.setAccessToken(accessToken);
        response.setExpiresIn(jwtService.getExpirationSeconds());
        response.setUser(
                new UserInfoDTO(user.getId(), user.getFullName(), user.getEmail())
        );

        return response;
    }

    public void logout(Jwt jwt) {
        if(jwt == null || jwt.getId() == null || jwt.getExpiresAt() == null || jwt.getSubject() == null) {
            throw new ApplicationException(ErrorCode.INVALID_TOKEN);
        }

        UUID jti;
        Long userId;

        try {
            jti = UUID.fromString(jwt.getId());
            userId = Long.valueOf(jwt.getSubject());
        } catch (IllegalArgumentException e) {
            throw new ApplicationException(ErrorCode.INVALID_TOKEN);
        }

        if(revokedTokenRepository.existsById(jti)) {
            throw new ApplicationException(ErrorCode.INVALID_TOKEN);
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ApplicationException(ErrorCode.INVALID_TOKEN));

        RevokedTokenEntity revokedToken = new RevokedTokenEntity();
        revokedToken.setJti(jti);
        revokedToken.setUser(user);
        revokedToken.setExpiresAt(jwt.getExpiresAt());

        revokedTokenRepository.save(revokedToken);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
