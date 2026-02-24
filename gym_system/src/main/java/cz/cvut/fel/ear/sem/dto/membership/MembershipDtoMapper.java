package cz.cvut.fel.ear.sem.dto.membership;

import cz.cvut.fel.ear.sem.domain.Membership;

public class MembershipDtoMapper {
    public static MembershipDto toDto(Membership m) {
        if (m == null) return null;
        final Long memberId = (m.getMember() != null) ? m.getMember().getId() : null;
        final Long paymentId = (m.getPayment() != null) ? m.getPayment().getId() : null;
        return new MembershipDto(
                m.getId(),
                m.getType(),
                m.getStartDate(),
                m.getEndDate(),
                memberId,
                paymentId
        );
    }
}
