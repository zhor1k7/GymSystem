package cz.cvut.fel.ear.sem.controllers;

import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import cz.cvut.fel.ear.sem.dto.auth.AuthMapper;
import cz.cvut.fel.ear.sem.dto.auth.AuthResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    //register member
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@RequestBody Member member) {
        return AuthMapper.toResponse(userService.registerMember(member));
    }
}
