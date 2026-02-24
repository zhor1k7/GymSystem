package cz.cvut.fel.ear.sem.dao;

import cz.cvut.fel.ear.sem.domain.Product;
import org.springframework.stereotype.Repository;

@Repository
public class ProductDao extends BaseDao<Product> {

    public ProductDao() {
        super(Product.class);
    }
}
