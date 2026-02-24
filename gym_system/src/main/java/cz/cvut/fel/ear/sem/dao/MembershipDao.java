package cz.cvut.fel.ear.sem.dao;

import cz.cvut.fel.ear.sem.domain.Membership;
import org.springframework.stereotype.Repository;

@Repository
public class MembershipDao extends BaseDao<Membership> {
    public MembershipDao() { super(Membership.class); }
}
