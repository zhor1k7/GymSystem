package cz.cvut.fel.ear.sem.dto.membership;

import java.time.LocalDate;

public record MembershipDto(
        Long id,
        String type,
        LocalDate startDate,
        LocalDate endDate,
        Long memberId,
        Long paymentId
) {}
