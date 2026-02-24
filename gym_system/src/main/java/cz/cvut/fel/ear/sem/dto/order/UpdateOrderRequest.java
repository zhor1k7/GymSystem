package cz.cvut.fel.ear.sem.dto.order;

import java.util.List;

/** Simple update: replaces items in the order. */
public record UpdateOrderRequest(
        List<CreateOrderItemRequest> items
) {}
