package cz.cvut.fel.ear.sem;

import cz.cvut.fel.ear.sem.dao.MemberDao;
import cz.cvut.fel.ear.sem.dao.ProfileDao;
import cz.cvut.fel.ear.sem.dao.VisitDao;
import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.domain.Profile;
import cz.cvut.fel.ear.sem.domain.Role;
import cz.cvut.fel.ear.sem.service.VisitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class CheckLevelUpAfterMultipleVisits {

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
        member.setPassword("123"); // OK for this test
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
    void fiveVisitsShouldLevelUpProfile() {

        Profile profile = member.getProfile();
        int initialLevel = profile.getLevel();

        // when
        for (int i = 0; i < 5; i++) {
            visitService.registerVisit(member);
        }

        // then
        Profile updatedProfile = profileDao.find(profile.getId());

        int expectedXp = 5 * 20; // 5 visits * 20 XP
        int expectedLevel = (int) Math.sqrt(expectedXp / 100.0) + 1;

        System.out.printf(
                "After 5 visits: XP=%d, Level=%d, Coins=%.0f%n",
                updatedProfile.getXp(),
                updatedProfile.getLevel(),
                updatedProfile.getCoins()
        );

        assertEquals(expectedXp, updatedProfile.getXp(), "XP should be correctly updated");
        assertEquals(expectedLevel, updatedProfile.getLevel(), "Level should be correctly calculated");
        assertTrue(updatedProfile.getLevel() > initialLevel, "Level should have increased");
    }
}
