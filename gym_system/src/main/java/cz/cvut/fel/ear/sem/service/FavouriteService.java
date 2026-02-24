package cz.cvut.fel.ear.sem.service;

import cz.cvut.fel.ear.sem.dao.MemberDao;
import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.domain.Product;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;

@Service
public class FavouriteService {

    private final MemberDao memberDao;

    public FavouriteService(MemberDao memberDao) {
        this.memberDao = memberDao;
    }

    @Transactional
    public void add(Member member, Product product) {
        Objects.requireNonNull(member);
        Objects.requireNonNull(product);

        Member managed = memberDao.find(member.getId());
        if (managed == null) {
            throw new IllegalArgumentException("Member not found");
        }

        managed.getFavouriteProducts().add(product);
    }

    @Transactional
    public void remove(Member member, Product product) {
        Objects.requireNonNull(member);
        Objects.requireNonNull(product);

        Member managed = memberDao.find(member.getId());
        if (managed == null) {
            throw new IllegalArgumentException("Member not found");
        }

        managed.getFavouriteProducts().remove(product);
    }

    @Transactional
    public Set<Product> getFavourites(Member member) {
        Objects.requireNonNull(member);

        Member managed = memberDao.find(member.getId());
        if (managed == null) {
            throw new IllegalArgumentException("Member not found");
        }

        return managed.getFavouriteProducts();
    }
}
