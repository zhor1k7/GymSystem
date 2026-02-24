package cz.cvut.fel.ear.sem.service;

import cz.cvut.fel.ear.sem.dao.ProfileDao;
import cz.cvut.fel.ear.sem.dao.VisitDao;
import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.domain.Profile;
import cz.cvut.fel.ear.sem.domain.Visit;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class VisitService {
    private final VisitDao visitDao;
    private final ProfileDao profileDao;

    public static final int XP_PER_VISIT = 20;


    public VisitService(VisitDao visitDao, ProfileDao profileDao) {
        this.visitDao = visitDao;
        this.profileDao = profileDao;
    }

    @Transactional
    public void registerVisit(Member member) {
        //create visit
        Visit visit = new Visit();
        visit.setMember(member);
        visit.setXpEarned(XP_PER_VISIT); // for now
        visitDao.persist(visit);

        //update profile
        Profile profile = member.getProfile();
        profile.addXp(visit.getXpEarned());


        // save profile
        profileDao.persist(profile);
    }


}
