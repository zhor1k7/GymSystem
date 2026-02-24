package cz.cvut.fel.ear.sem.controllers;

import cz.cvut.fel.ear.sem.dto.membership.CreateMembershipRequest;
import cz.cvut.fel.ear.sem.dto.membership.MembershipDto;
import cz.cvut.fel.ear.sem.dto.membership.MembershipDtoMapper;
import cz.cvut.fel.ear.sem.dto.membership.UpdateMembershipRequest;
import cz.cvut.fel.ear.sem.service.MembershipService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memberships")
public class MembershipController {

    private final MembershipService membershipService;

    public MembershipController(MembershipService membershipService) {
        this.membershipService = membershipService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public MembershipDto create(@RequestBody CreateMembershipRequest req) {
        return MembershipDtoMapper.toDto(
                membershipService.create(req.memberId(), req.type(), req.startDate(), req.endDate())
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MembershipDto get(@PathVariable Long id) {
        return MembershipDtoMapper.toDto(membershipService.find(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<MembershipDto> list() {
        return membershipService.findAll().stream().map(MembershipDtoMapper::toDto).toList();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MembershipDto update(@PathVariable Long id, @RequestBody UpdateMembershipRequest req) {
        return MembershipDtoMapper.toDto(
                membershipService.update(id, req.type(), req.startDate(), req.endDate())
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        membershipService.delete(id);
    }
}
