package cz.cvut.fel.ear.sem.dto.order;

import cz.cvut.fel.ear.sem.domain.OrderStatus;

import java.util.List;

public record OrderDto(
        Long id,
        Long memberId,
        List<OrderItemDto> items,
        double totalCost,
        OrderStatus orderStatus
) {}
