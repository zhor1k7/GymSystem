package cz.cvut.fel.ear.sem.domain;

import jakarta.persistence.*;
import lombok.Getter; import lombok.Setter;
import java.util.*;

@Getter @Setter
@Entity
@Table(name="orders")
public class Order extends AbstractEntity{
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name="member_id")
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.CREATED;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<OrderItem> items = new ArrayList<>();

    public void addItem(Product product, int amount) {
        OrderItem item = new OrderItem();
        item.setOrder(this);
        item.setProduct(product);
        item.setAmount(amount);
        items.add(item);
    }

    public double totalCost() {
        return items.stream().mapToDouble(i -> i.getAmount() * i.getProduct().getPrice()).sum();
    }
}
