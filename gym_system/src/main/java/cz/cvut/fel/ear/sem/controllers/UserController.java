package cz.cvut.fel.ear.sem.controllers;

import cz.cvut.fel.ear.sem.domain.Admin;
import cz.cvut.fel.ear.sem.domain.User;
import cz.cvut.fel.ear.sem.dto.UserDto;
import cz.cvut.fel.ear.sem.dto.UserUpdateDto;
import cz.cvut.fel.ear.sem.dto.mapper.UserDtoMapper;
import cz.cvut.fel.ear.sem.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserDtoMapper dtoMapper;
    private final UserService userService;

    public UserController(UserDtoMapper dtoMapper, UserService userService) {
        this.dtoMapper = dtoMapper;
        this.userService = userService;
    }


    //create admin
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admins")
    public Admin createAdmin(@RequestBody Admin admin) {
        return userService.createAdmin(admin);
    }


    // get all users
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<UserDto> findAll() {
        return dtoMapper.toDtoList(userService.findAll());
    }

    // get user by id
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/id/{id}")
    public UserDto findById(@PathVariable Long id) {
        return dtoMapper.toDto(userService.find(id));
    }

    // get user by login
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/login/{login}")
    public UserDto findByLogin(@PathVariable String login) {
        return dtoMapper.toDto(userService.findByLogin(login));
    }

    // get user by email
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/email/{email}")
    public UserDto findByEmail(@PathVariable String email) {
        User user = userService.findByEmail(email);
        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found"
            );
        }
        return dtoMapper.toDto(user);
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public UserDto update(
            @PathVariable Long id,
            @RequestBody UserUpdateDto dto
    ) {
        return dtoMapper.toDto(
                userService.update(id, dto)
        );
    }

    // delete user
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userService.remove(id);
    }
}
