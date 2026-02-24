package cz.cvut.fel.ear.sem.dto.auth;

public record AuthResponse(
        Long id,
        String login,
        String name,
        String surname,
        String email,
        String role
) {}
