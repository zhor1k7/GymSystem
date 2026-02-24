package cz.cvut.fel.ear.sem.dao;

import cz.cvut.fel.ear.sem.domain.Visit;
import org.springframework.stereotype.Repository;

@Repository
public class VisitDao extends BaseDao<Visit>{
    public VisitDao() {
        super(Visit.class);
    }
}
