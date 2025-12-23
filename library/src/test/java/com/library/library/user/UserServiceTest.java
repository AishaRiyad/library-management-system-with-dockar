package com.library.library.user;

import com.library.library.user.dto.CreateUserRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepo userRepo;
    @Mock private PasswordEncoder encoder;

    @InjectMocks private UserService userService;

    @Test
    void create_success() {
        CreateUserRequest req = new CreateUserRequest();
        req.setUsername("u1");
        req.setPassword("p1");
        req.setRole(Role.AUTHOR);
        req.setEnabled(true);

        when(userRepo.existsByUsername("u1")).thenReturn(false);
        when(encoder.encode("p1")).thenReturn("HASH");
        when(userRepo.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(99L);
            return u;
        });

        var res = userService.create(req);

        assertEquals(99L, res.getId());
        assertEquals("u1", res.getUsername());
        assertEquals(Role.AUTHOR, res.getRole());
        assertTrue(res.getEnabled());
        assertNotNull(res.getCreatedAtEpoch());
    }

    @Test
    void create_usernameExists_throws() {
        CreateUserRequest req = new CreateUserRequest();
        req.setUsername("u1");
        req.setPassword("p1");
        req.setRole(Role.CUSTOMER);
        req.setEnabled(true);

        when(userRepo.existsByUsername("u1")).thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> userService.create(req));
        assertEquals("username already exists", ex.getMessage());
        verify(userRepo, never()).save(any());
    }

    @Test
    void listAll_returnsMappedUsers() {
        User u = new User();
        u.setId(1L);
        u.setUsername("x");
        u.setRole(Role.ADMIN);
        u.setEnabled(true);
        u.setCreatedAtEpoch(123L);

        when(userRepo.findAll()).thenReturn(List.of(u));

        var res = userService.listAll();

        assertEquals(1, res.size());
        assertEquals("x", res.get(0).getUsername());
        assertEquals(Role.ADMIN, res.get(0).getRole());
    }
}
