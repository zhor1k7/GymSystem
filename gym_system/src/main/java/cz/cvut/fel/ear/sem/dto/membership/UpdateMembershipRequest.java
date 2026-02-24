package cz.cvut.fel.ear.sem.dto.membership;

import java.time.LocalDate;

public record UpdateMembershipRequest(
        String type,
        LocalDate startDate,
        LocalDate endDate
) {}
