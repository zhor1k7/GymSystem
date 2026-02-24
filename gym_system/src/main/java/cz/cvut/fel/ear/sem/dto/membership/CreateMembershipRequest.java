package cz.cvut.fel.ear.sem.dto.membership;

import java.time.LocalDate;

public record CreateMembershipRequest(
        Long memberId,
        String type,
        LocalDate startDate,
        LocalDate endDate
) {}
