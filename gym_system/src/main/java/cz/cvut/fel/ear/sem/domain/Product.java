package cz.cvut.fel.ear.sem.domain;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.util.Set;

@Getter @Setter
@Entity
public class Product extends AbstractEntity{

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double price;
    private String description;

    @ManyToMany(mappedBy = "favouriteProducts")
    private Set<Member> likedBy;
}
    