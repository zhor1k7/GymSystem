package cz.cvut.fel.ear.sem.dto.auth;

import cz.cvut.fel.ear.sem.domain.User;

public class AuthMapper {

    public static AuthResponse toResponse(User u) {
        if (u == null) return null;
        return new AuthResponse(
                u.getId(),
                u.getLogin(),
                u.getName(),
                u.getSurname(),
                u.getEmail(),
                u.getRole().name()
        );
    }
}
