package cz.cvut.fel.ear.sem.service;

import cz.cvut.fel.ear.sem.dao.ProductDao;
import cz.cvut.fel.ear.sem.domain.Product;
import cz.cvut.fel.ear.sem.exception.PersistenceException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class ProductService {

    private final ProductDao productDao;

    public ProductService(ProductDao productDao) {
        this.productDao = productDao;
    }


    //read
    @Transactional
    public Product find(Long id) {
        Objects.requireNonNull(id);
        return productDao.find(id);
    }

    @Transactional
    public List<Product> findAll() {
        return productDao.findAll();
    }

    //create

    @Transactional
    public Product create(Product product) {
        Objects.requireNonNull(product);

        if (product.getPrice() < 0) {
            throw new IllegalArgumentException("Product price must be >= 0");
        }

        productDao.persist(product);
        return product;
    }

    //update

    @Transactional
    public Product update(Product updated) {
        Objects.requireNonNull(updated);
        Objects.requireNonNull(updated.getId());

        Product existing = productDao.find(updated.getId());
        if (existing == null) {
            throw new PersistenceException("Product not found", null);
        }

        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setPrice(updated.getPrice());

        return existing;
    }


    //deletee
    @Transactional
    public void remove(Long id) {
        Objects.requireNonNull(id);

        Product product = productDao.find(id);
        if (product == null) {
            throw new PersistenceException("Product not found", null);
        }

        productDao.remove(product);
    }
}
