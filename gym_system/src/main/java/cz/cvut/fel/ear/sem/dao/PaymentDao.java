package cz.cvut.fel.ear.sem.dao;

import cz.cvut.fel.ear.sem.domain.Payment;

public class PaymentDao extends BaseDao<Payment> {
    public PaymentDao() {
        super(Payment.class);
    }

}
