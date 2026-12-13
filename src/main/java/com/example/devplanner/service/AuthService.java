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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthService {
    private static final String REGISTERATION_SUCCES = "Account created successfully";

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
        if(userRepository.existsByEmail(request.getEmail())) {
            throw new ApplicationException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        UserEntity entity = new UserEntity();
        entity.setEmail(request.getEmail());
        entity.setFullName(request.getFullName());
        entity.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        userRepository.save(entity);

//        Logic to trigger registration success email

        return REGISTERATION_SUCCES;
    }

    public UserLoginResponseDTO login(UserLoginRequestDTO request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String accessToken = jwtService.generateToken(request.getEmail());

        UserLoginResponseDTO response = new UserLoginResponseDTO();
        response.setTokenType("Bearer");
        response.setAccessToken(accessToken);
        response.setExpiresIn(jwtService.getExpiration());
        response.setUser(new UserInfoDTO(request.getEmail()));

        return response;
    }

    public void logout(Jwt jwt) {
        if(jwt.getId() == null || jwt.getExpiresAt() == null) {
            throw new ApplicationException(ErrorCode.INVALID_TOKEN);
        }

        RevokedTokenEntity entity = new RevokedTokenEntity();
        entity.setTokenId(jwt.getId());
        entity.setExpiresAt(jwt.getExpiresAt());
        entity.setRevokedAt(Instant.now());

        revokedTokenRepository.save(entity);
    }
}
