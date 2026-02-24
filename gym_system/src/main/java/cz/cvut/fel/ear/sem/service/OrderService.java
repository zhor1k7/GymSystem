package cz.cvut.fel.ear.sem.service;

import cz.cvut.fel.ear.sem.dao.MemberDao;
import cz.cvut.fel.ear.sem.dao.OrderDao;
import cz.cvut.fel.ear.sem.dao.ProductDao;
import cz.cvut.fel.ear.sem.domain.Member;
import cz.cvut.fel.ear.sem.domain.Order;
import cz.cvut.fel.ear.sem.domain.OrderStatus;
import cz.cvut.fel.ear.sem.domain.Product;
import cz.cvut.fel.ear.sem.exception.NotEnoughCoinsException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class OrderService {

    private final MemberDao memberDao;
    private final OrderDao orderDao;
    private final ProductDao productDao;

    public OrderService(MemberDao memberDao, OrderDao orderDao, ProductDao productDao) {
        this.memberDao = memberDao;
        this.orderDao = orderDao;
        this.productDao = productDao;
    }

    public Order find(Long id) {
        Objects.requireNonNull(id);
        Order o = orderDao.find(id);
        if (o == null) throw new IllegalArgumentException("Order not found");
        return o;
    }

    public List<Order> findAll() {
        return orderDao.findAll();
    }

    @Transactional
    public Order create(Long memberId, List<ItemSpec> items) {
        Objects.requireNonNull(memberId);
        Objects.requireNonNull(items);
        if (items.isEmpty()) throw new IllegalArgumentException("Order must contain at least one item");

        Member member = memberDao.find(memberId);
        if (member == null) throw new IllegalArgumentException("Member not found");

        Order order = new Order();
        order.setMember(member);

        for (ItemSpec spec : items) {
            if (spec == null) continue;
            if (spec.amount() <= 0) throw new IllegalArgumentException("Amount must be > 0");
            Product product = productDao.find(spec.productId());
            if (product == null) throw new IllegalArgumentException("Product not found: " + spec.productId());
            order.addItem(product, spec.amount());
        }

        orderDao.persist(order);
        member.getOrders().add(order); // держим обе стороны связи консистентными
        return order;
    }

    @Transactional
    public Order pay(Long orderId) {
        Objects.requireNonNull(orderId);

        Order order = find(orderId);

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new IllegalStateException("Order is not payable");
        }

        Member member = order.getMember();
        if (member == null) {
            throw new IllegalStateException("Order has no member");
        }

        double totalPrice = order.getItems().stream()
                .mapToDouble(i -> i.getProduct().getPrice() * i.getAmount())
                .sum();

        double coins = member.getProfile().getCoins();
        if (coins < totalPrice) {
            throw new NotEnoughCoinsException();
        }

        //minus coins
        member.getProfile().setCoins(coins - totalPrice);


        order.setStatus(OrderStatus.PAID);

        return order;
    }

    @Transactional
    public Order replaceItems(Long orderId, List<ItemSpec> items) {
        Objects.requireNonNull(orderId);
        Objects.requireNonNull(items);

        Order managed = find(orderId);
        managed.getItems().clear(); // orphanRemoval=true => старые OrderItem удалятся

        for (ItemSpec spec : items) {
            if (spec == null) continue;
            if (spec.amount() <= 0) throw new IllegalArgumentException("Amount must be > 0");
            Product product = productDao.find(spec.productId());
            if (product == null) throw new IllegalArgumentException("Product not found: " + spec.productId());
            managed.addItem(product, spec.amount());
        }

        return orderDao.update(managed);
    }

    @Transactional
    public void delete(Long id) {
        Objects.requireNonNull(id);
        Order managed = find(id);
        if (managed.getMember() != null) {
            managed.getMember().getOrders().removeIf(x -> Objects.equals(x.getId(), managed.getId()));
        }
        orderDao.remove(managed);
    }

    /** Helper for controller -> service mapping. */
    public record ItemSpec(Long productId, int amount) {}

    @Transactional
    public Order buyProduct(Member member, Product product) {
        Objects.requireNonNull(member);
        Objects.requireNonNull(product);

        Member managed = memberDao.find(member.getId());
        if (managed == null) throw new IllegalArgumentException("Member not found");

        double price = product.getPrice();
        double coins = managed.getProfile().getCoins();
        if (coins < price) throw new NotEnoughCoinsException();

        managed.getProfile().setCoins(coins - price);
        managed.getProfile().addXp(10);

        Order order = new Order();
        order.setMember(managed);
        order.addItem(product, 1);

        orderDao.persist(order);
        return order;
    }
}
