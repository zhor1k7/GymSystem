package cz.cvut.fel.ear.sem.dto.order;

import java.util.List;

public record CreateOrderRequest(
        Long memberId,
        List<CreateOrderItemRequest> items
) {}
