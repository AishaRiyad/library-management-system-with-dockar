package com.library.library.user;

import com.library.library.user.dto.CreateUserRequest;
import com.library.library.user.dto.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder encoder;

    public UserService(UserRepo userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    public UserResponse create(CreateUserRequest req) {
        if (userRepo.existsByUsername(req.getUsername())) {
            throw new IllegalStateException("username already exists");
        }

        User u = User.builder()
                .username(req.getUsername())
                .passwordHash(encoder.encode(req.getPassword()))
                .role(req.getRole())
                .enabled(req.getEnabled())
                .createdAtEpoch(System.currentTimeMillis())
                .build();

        u = userRepo.save(u);

        return new UserResponse(
                u.getId(),
                u.getUsername(),
                u.getRole(),
                u.getEnabled(),
                u.getCreatedAtEpoch()
        );
    }

    public List<UserResponse> listAll() {
        return userRepo.findAll().stream()
                .map(u -> new UserResponse(
                        u.getId(),
                        u.getUsername(),
                        u.getRole(),
                        u.getEnabled(),
                        u.getCreatedAtEpoch()
                ))
                .toList();
    }
}
