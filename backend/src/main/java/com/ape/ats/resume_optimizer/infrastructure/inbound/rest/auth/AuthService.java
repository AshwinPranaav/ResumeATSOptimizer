package com.ape.ats.resume_optimizer.infrastructure.inbound.rest.auth;

import com.ape.ats.resume_optimizer.infrastructure.inbound.rest.dto.AuthRequest;
import com.ape.ats.resume_optimizer.infrastructure.inbound.rest.dto.AuthResponse;
import com.ape.ats.resume_optimizer.infrastructure.inbound.rest.security.JwtService;
import com.ape.ats.resume_optimizer.infrastructure.outbound.database.UserRepository;
import com.ape.ats.resume_optimizer.infrastructure.outbound.database.entity.UserEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    
    public AuthResponse register(AuthRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Email is already registered");
        }
        
        // 1. Hash the password
        String hashedPassword = passwordEncoder.encode(request.password());

        // 2. Save the real user with a random UUID
        UserEntity newUser = new UserEntity(request.email(), hashedPassword);
        userRepository.save(newUser);

        // 3. Generate their JWT
        String token = jwtService.generateToken(newUser.getId());
        return new AuthResponse(token, newUser.getId());
    }
    
    public AuthResponse login(AuthRequest request) {
        // 1. Find the user
        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        
        // 2. Verify the password matches the hash
        if(!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        
        // 3. Generate the JWT
        String token = jwtService.generateToken(user.getId());
        return new AuthResponse(token, user.getId());
    }
}
