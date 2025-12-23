package com.library.library.auth;

import com.library.library.auth.dto.AdminSignupRequest;
import com.library.library.auth.dto.LoginRequest;
import com.library.library.auth.dto.LoginResponse;
import com.library.library.user.Role;
import com.library.library.user.User;
import com.library.library.user.UserRepo;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepo userRepo;
    private final PasswordEncoder encoder;
    private final String adminSignupKey;


    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UserRepo userRepo,
                          PasswordEncoder encoder,
                          @Value("${security.admin-signup-key}") String adminSignupKey) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.adminSignupKey = adminSignupKey;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );

        var u = userRepo.findByUsername(req.getUsername()).orElseThrow();
        String token = jwtService.generateToken(u.getUsername(), u.getRole().name());
        return new LoginResponse(token);
    }

    @PostMapping("/admin-signup")
    public LoginResponse adminSignup(@Valid @RequestBody AdminSignupRequest req) {
        String username = req.getUsername().trim();

        if (!req.getAdminKey().equals(adminSignupKey)) {
            throw new IllegalStateException("invalid admin signup key");
        }

        if (userRepo.existsByUsername(username)) {
            throw new IllegalStateException("username already exists");
        }

        User u = User.builder()
                .username(username)
                .passwordHash(encoder.encode(req.getPassword()))
                .role(Role.ADMIN)
                .enabled(true)
                .createdAtEpoch(System.currentTimeMillis())
                .build();

        userRepo.save(u);

        String token = jwtService.generateToken(u.getUsername(), u.getRole().name());
        return new LoginResponse(token);
    }
}

