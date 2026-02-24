package cz.cvut.fel.ear.sem.dto;

public record UserUpdateDto(
        String login,
        String name,
        String surname,
        String email,
        String phoneNumber
) {}
