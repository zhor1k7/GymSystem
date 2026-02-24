package cz.cvut.fel.ear.sem.service;

import cz.cvut.fel.ear.sem.dao.MemberDao;
import cz.cvut.fel.ear.sem.dao.MembershipDao;
import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.domain.Membership;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class MembershipService {

    private final MembershipDao membershipDao;
    private final MemberDao memberDao;

    public MembershipService(MembershipDao membershipDao, MemberDao memberDao) {
        this.membershipDao = membershipDao;
        this.memberDao = memberDao;
    }

    public Membership find(Long id) {
        Objects.requireNonNull(id);
        final Membership m = membershipDao.find(id);
        if (m == null) throw new IllegalArgumentException("Membership not found");
        return m;
    }

    public List<Membership> findAll() {
        return membershipDao.findAll();
    }

    @Transactional
    public Membership create(Long memberId, String type, LocalDate startDate, LocalDate endDate) {
        Objects.requireNonNull(memberId);
        Objects.requireNonNull(type);

        Member member = memberDao.find(memberId);
        if (member == null) throw new IllegalArgumentException("Member not found");

        Membership m = new Membership();
        m.setMember(member);
        m.setType(type);
        m.setStartDate(startDate);
        m.setEndDate(endDate);

        membershipDao.persist(m);
        member.getMemberships().add(m);

        return m;
    }

    @Transactional
    public Membership update(Long id, String type, LocalDate startDate, LocalDate endDate) {
        Objects.requireNonNull(id);
        Membership managed = find(id);
        if (type != null) managed.setType(type);
        if (startDate != null) managed.setStartDate(startDate);
        if (endDate != null) managed.setEndDate(endDate);
        return membershipDao.update(managed);
    }

    @Transactional
    public void delete(Long id) {
        Objects.requireNonNull(id);
        Membership managed = find(id);
        if (managed.getMember() != null) {
            managed.getMember().getMemberships().removeIf(x -> Objects.equals(x.getId(), managed.getId()));
        }
        membershipDao.remove(managed);
    }
}
