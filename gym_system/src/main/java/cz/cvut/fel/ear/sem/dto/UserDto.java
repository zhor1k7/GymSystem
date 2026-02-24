package cz.cvut.fel.ear.sem.dto;

public record UserDto(
        Long id,
        String login,
        String name,
        String surname,
        String email,
        String role
) {}
