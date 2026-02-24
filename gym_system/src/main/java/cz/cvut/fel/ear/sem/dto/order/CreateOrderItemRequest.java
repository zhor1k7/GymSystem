package cz.cvut.fel.ear.sem.dto.order;

public record CreateOrderItemRequest(
        Long productId,
        int amount
) {}
