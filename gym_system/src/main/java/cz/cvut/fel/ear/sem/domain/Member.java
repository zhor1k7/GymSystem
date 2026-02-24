package cz.cvut.fel.ear.sem.domain;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import org.springframework.stereotype.Repository;

import java.util.*;

@Getter @Setter

@Entity
public class Member extends User {

    @OneToOne(mappedBy = "member", cascade = CascadeType.ALL, optional = false)
    private Profile profile;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL)
    private List<Membership> memberships = new ArrayList<>();

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL)
    private List<Visit> visits = new ArrayList<>();

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL)
    private List<Order> orders = new ArrayList<>();


    @ManyToMany
    @JoinTable(name="favourites",
            joinColumns=@JoinColumn(name="member_id"),
            inverseJoinColumns=@JoinColumn(name="product_id"))
    private Set<Product> favouriteProducts = new HashSet<>();
}
