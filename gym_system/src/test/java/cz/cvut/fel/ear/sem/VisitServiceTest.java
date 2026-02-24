package cz.cvut.fel.ear.sem;

import cz.cvut.fel.ear.sem.domain.Role;
import cz.cvut.fel.ear.sem.service.VisitService;
import cz.cvut.fel.ear.sem.dao.MemberDao;
import cz.cvut.fel.ear.sem.dao.ProfileDao;
import cz.cvut.fel.ear.sem.dao.VisitDao;
import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.domain.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class VisitServiceTest {

    @Autowired
    private VisitService visitService;

    @Autowired
    private MemberDao memberDao;

    @Autowired
    private ProfileDao profileDao;

    @Autowired
    private VisitDao visitDao;

    private Member member;

    @BeforeEach
    void setUp() {

        member = new Member();
        member.setLogin("john");
        member.setPassword("123"); // OK for test
        member.setName("John");
        member.setSurname("Doe");
        member.setEmail("john@example.com");
        member.setRole(Role.MEMBER);

        Profile profile = new Profile();
        profile.setXp(0);
        profile.setLevel(1);
        profile.setCoins(0);

        profile.setMember(member);
        member.setProfile(profile);

        memberDao.persist(member);
        profileDao.persist(profile);
    }

    @Test
    void registerVisit_shouldIncreaseXPInProfile() {

        int xpBefore = member.getProfile().getXp();

        // when
        visitService.registerVisit(member);

        // then
        Profile updatedProfile = profileDao.find(member.getProfile().getId());
        int xpAfter = updatedProfile.getXp();

        assertTrue(xpAfter > xpBefore, "XP should increase after visit");
        assertEquals(20, xpAfter - xpBefore, "Each visit should give 20 XP");
    }
}
