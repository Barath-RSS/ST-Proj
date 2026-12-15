package com.forge.builder.service;

import com.forge.builder.domain.User;
import com.forge.builder.repository.UserRepository;
import com.forge.builder.security.JwtService;
import com.forge.builder.web.dto.AuthRequest;
import com.forge.builder.web.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registrationStoresTheNameAndReturnsItWithTheSession() {
        when(userRepository.existsByEmailIgnoreCase("user@example.test")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.issue(any(User.class))).thenReturn("signed-token");

        var response = authService.register(new RegisterRequest(
                "  Forge User  ",
                " User@Example.Test ",
                "password123"));

        assertEquals("Forge User", response.name());
        assertEquals("user@example.test", response.email());
        assertEquals("signed-token", response.token());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void loginReturnsTheStoredDisplayName() {
        User user = new User("Forge User", "user@example.test", "bcrypt-hash");
        when(userRepository.findByEmailIgnoreCase("user@example.test")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "bcrypt-hash")).thenReturn(true);
        when(jwtService.issue(user)).thenReturn("signed-token");

        var response = authService.login(new AuthRequest(" User@Example.Test ", "password123"));

        assertEquals("Forge User", response.name());
        assertEquals("user@example.test", response.email());
        assertEquals("signed-token", response.token());
    }
}
