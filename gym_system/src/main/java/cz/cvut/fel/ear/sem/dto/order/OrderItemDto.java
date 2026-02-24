package cz.cvut.fel.ear.sem.dto.order;

public record OrderItemDto(
        Long id,
        Long productId,
        String productName,
        double productPrice,
        int amount,
        double subtotal
) {}
