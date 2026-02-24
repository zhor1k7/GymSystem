package cz.cvut.fel.ear.sem.controllers;

import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.domain.User;
import cz.cvut.fel.ear.sem.service.UserService;
import cz.cvut.fel.ear.sem.service.VisitService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/visits")
public class VisitController {

    private final VisitService visitService;
    private final UserService userService;

    public VisitController(VisitService visitService, UserService userService) {
        this.visitService = visitService;
        this.userService = userService;
    }

    /**
     * Register visit for member
     */
    @PostMapping("/member/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    public void registerVisit(@PathVariable Long id) {

        User user = userService.find(id);

        if (!(user instanceof Member)) {
            throw new IllegalArgumentException("User is not a member");
        }

        visitService.registerVisit((Member) user);
    }
}
