package cz.cvut.fel.ear.sem.controllers;

import cz.cvut.fel.ear.sem.dto.order.CreateOrderRequest;
import cz.cvut.fel.ear.sem.dto.order.OrderDto;
import cz.cvut.fel.ear.sem.dto.order.OrderDtoMapper;
import cz.cvut.fel.ear.sem.dto.order.UpdateOrderRequest;
import cz.cvut.fel.ear.sem.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }


    @PostMapping("/{id}/pay")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pay(@PathVariable Long id) {
        orderService.pay(id);
    }

    /** CRUD: create order with multiple items. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto create(@RequestBody CreateOrderRequest req) {
        final List<OrderService.ItemSpec> items =
                (req.items() == null) ? List.of()
                        : req.items().stream().map(i -> new OrderService.ItemSpec(i.productId(), i.amount())).toList();
        return OrderDtoMapper.toDto(orderService.create(req.memberId(), items));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderDto get(@PathVariable Long id) {
        return OrderDtoMapper.toDto(orderService.find(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderDto> list() {
        return orderService.findAll().stream().map(OrderDtoMapper::toDto).toList();
    }

    /** Replace order items. */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderDto update(@PathVariable Long id, @RequestBody UpdateOrderRequest req) {
        final List<OrderService.ItemSpec> items =
                (req.items() == null) ? List.of()
                        : req.items().stream().map(i -> new OrderService.ItemSpec(i.productId(), i.amount())).toList();
        return OrderDtoMapper.toDto(orderService.replaceItems(id, items));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        orderService.delete(id);
    }
}
