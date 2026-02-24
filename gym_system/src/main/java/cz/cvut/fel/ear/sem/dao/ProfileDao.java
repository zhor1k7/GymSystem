package cz.cvut.fel.ear.sem.dao;

import cz.cvut.fel.ear.sem.domain.Profile;
import org.springframework.stereotype.Repository;

@Repository
public class ProfileDao extends BaseDao<Profile>{
    public ProfileDao() {
        super(Profile.class);
    }
}
