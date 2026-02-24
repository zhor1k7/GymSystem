package cz.cvut.fel.ear.sem.dao;

import cz.cvut.fel.ear.sem.domain.Order;
import org.springframework.stereotype.Repository;

@Repository
public class OrderDao extends BaseDao<Order>{
    public OrderDao() {
        super(Order.class);
    }
}
