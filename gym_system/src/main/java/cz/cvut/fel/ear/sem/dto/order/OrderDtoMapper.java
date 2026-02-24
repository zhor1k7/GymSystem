package cz.cvut.fel.ear.sem.dto.order;

import cz.cvut.fel.ear.sem.domain.Order;
import cz.cvut.fel.ear.sem.domain.OrderItem;

import java.util.List;

public class OrderDtoMapper {

    public static OrderDto toDto(Order order) {
        if (order == null) return null;
        final List<OrderItemDto> items = order.getItems().stream().map(OrderDtoMapper::toDto).toList();
        final Long memberId = order.getMember() != null ? order.getMember().getId() : null;
        return new OrderDto(order.getId(), memberId, items, order.totalCost(), order.getStatus());
    }

    public static OrderItemDto toDto(OrderItem item) {
        if (item == null) return null;
        final var p = item.getProduct();
        final Long productId = p != null ? p.getId() : null;
        final String productName = p != null ? p.getName() : null;
        final double price = p != null ? p.getPrice() : 0d;
        final double subtotal = item.getAmount() * price;
        return new OrderItemDto(item.getId(), productId, productName, price, item.getAmount(), subtotal);
    }
}
