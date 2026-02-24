package cz.cvut.fel.ear.sem.domain;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;

@Getter @Setter
@Entity
public class OrderItem extends AbstractEntity{
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int amount;

    @ManyToOne @JoinColumn(name="order_id")
    private Order order;

    @ManyToOne @JoinColumn(name="product_id")
    private Product product;
}
