package cz.cvut.fel.ear.sem.dao;

import cz.cvut.fel.ear.sem.domain.Admin;
import org.springframework.stereotype.Repository;

@Repository
public class AdminDao extends BaseDao<Admin>{
    public AdminDao() { super(Admin.class); }
}
