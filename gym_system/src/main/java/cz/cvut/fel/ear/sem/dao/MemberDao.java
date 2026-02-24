package cz.cvut.fel.ear.sem.dao;

import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.domain.Product;
import org.springframework.stereotype.Repository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Repository
public class MemberDao extends BaseDao<Member>{
    public MemberDao() { super(Member.class); }



    public Set<Product> findFavouriteProducts(Long memberId) {
        return new HashSet<>(
                em.createQuery(
                                "SELECT p FROM Member m JOIN m.favouriteProducts p WHERE m.id = :id",
                                Product.class
                        )
                        .setParameter("id", memberId)
                        .getResultList()
        );
    }
}

