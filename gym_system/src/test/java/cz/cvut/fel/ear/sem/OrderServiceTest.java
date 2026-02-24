package cz.cvut.fel.ear.sem;

import cz.cvut.fel.ear.sem.dao.MemberDao;
import cz.cvut.fel.ear.sem.dao.OrderDao;
import cz.cvut.fel.ear.sem.dao.ProductDao;
import cz.cvut.fel.ear.sem.domain.*;
import cz.cvut.fel.ear.sem.exception.NotEnoughCoinsException;
import cz.cvut.fel.ear.sem.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private MemberDao memberDao;

    @Mock
    private OrderDao orderDao;

    @Mock
    private ProductDao productDao;

    @InjectMocks
    private OrderService orderService;

    private Member testMember;
    private Product testProduct1;
    private Product testProduct2;
    private Order testOrder;
    private Profile testProfile;

    @BeforeEach
    void setUp() {

        testMember = new Member();
        testMember.setId(1L);
        testMember.setLogin("testuser");
        testMember.setOrders(new ArrayList<>());

        testProfile = new Profile();
        testProfile.setCoins(1000.0);
        testProfile.setMember(testMember);
        testMember.setProfile(testProfile);


        testProduct1 = new Product();
        testProduct1.setId(1L);
        testProduct1.setName("Product 1");
        testProduct1.setPrice(100.0);

        testProduct2 = new Product();
        testProduct2.setId(2L);
        testProduct2.setName("Product 2");
        testProduct2.setPrice(200.0);


        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setMember(testMember);
        testOrder.setStatus(OrderStatus.CREATED);
    }

    @Test
    void find_WithValidId_ReturnsOrder() {
        when(orderDao.find(1L)).thenReturn(testOrder);

        Order result = orderService.find(1L);

        assertNotNull(result);
        assertEquals(testOrder.getId(), result.getId());
        verify(orderDao).find(1L);
    }

    @Test
    void find_WithNullId_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> orderService.find(null));
    }

    @Test
    void find_WithNonExistentId_ThrowsIllegalArgumentException() {
        when(orderDao.find(999L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> orderService.find(999L));
    }

    @Test
    void findAll_ReturnsAllOrders() {
        List<Order> orders = List.of(testOrder);
        when(orderDao.findAll()).thenReturn(orders);

        List<Order> result = orderService.findAll();

        assertEquals(1, result.size());
        verify(orderDao).findAll();
    }

    @Test
    void create_WithValidData_CreatesOrder() {
        List<OrderService.ItemSpec> items = List.of(
                new OrderService.ItemSpec(1L, 2),
                new OrderService.ItemSpec(2L, 1)
        );

        when(memberDao.find(1L)).thenReturn(testMember);
        when(productDao.find(1L)).thenReturn(testProduct1);
        when(productDao.find(2L)).thenReturn(testProduct2);

        Order result = orderService.create(1L, items);

        assertNotNull(result);
        assertEquals(testMember, result.getMember());
        assertEquals(2, result.getItems().size());
        verify(orderDao).persist(any(Order.class));
    }

    @Test
    void create_WithNullMemberId_ThrowsNullPointerException() {
        List<OrderService.ItemSpec> items = List.of(new OrderService.ItemSpec(1L, 1));

        assertThrows(NullPointerException.class, () -> orderService.create(null, items));
    }

    @Test
    void create_WithEmptyItems_ThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.create(1L, List.of()));
    }

    @Test
    void create_WithNonExistentMember_ThrowsIllegalArgumentException() {
        when(memberDao.find(999L)).thenReturn(null);
        List<OrderService.ItemSpec> items = List.of(new OrderService.ItemSpec(1L, 1));

        assertThrows(IllegalArgumentException.class,
                () -> orderService.create(999L, items));
    }

    @Test
    void create_WithInvalidAmount_ThrowsIllegalArgumentException() {
        when(memberDao.find(1L)).thenReturn(testMember);
        List<OrderService.ItemSpec> items = List.of(new OrderService.ItemSpec(1L, -1));

        assertThrows(IllegalArgumentException.class,
                () -> orderService.create(1L, items));
    }

    @Test
    void create_WithNonExistentProduct_ThrowsIllegalArgumentException() {
        when(memberDao.find(1L)).thenReturn(testMember);
        when(productDao.find(999L)).thenReturn(null);
        List<OrderService.ItemSpec> items = List.of(new OrderService.ItemSpec(999L, 1));

        assertThrows(IllegalArgumentException.class,
                () -> orderService.create(1L, items));
    }

    @Test
    void pay_WithValidOrder_UpdatesStatusAndDeductsCoins() {
        testOrder.addItem(testProduct1, 2); // 200 coins total
        when(orderDao.find(1L)).thenReturn(testOrder);

        Order result = orderService.pay(1L);

        assertEquals(OrderStatus.PAID, result.getStatus());
        assertEquals(800.0, testMember.getProfile().getCoins());
    }

    @Test
    void pay_WithInsufficientCoins_ThrowsNotEnoughCoinsException() {
        testOrder.addItem(testProduct1, 20); // 2000 coins needed, only 1000 available
        testProfile.setCoins(1000.0);
        when(orderDao.find(1L)).thenReturn(testOrder);

        assertThrows(NotEnoughCoinsException.class, () -> orderService.pay(1L));
    }

    @Test
    void pay_WithNonCreatedStatus_ThrowsIllegalStateException() {
        testOrder.setStatus(OrderStatus.PAID);
        when(orderDao.find(1L)).thenReturn(testOrder);

        assertThrows(IllegalStateException.class, () -> orderService.pay(1L));
    }

    @Test
    void pay_WithNoMember_ThrowsIllegalStateException() {
        testOrder.setMember(null);
        when(orderDao.find(1L)).thenReturn(testOrder);

        assertThrows(IllegalStateException.class, () -> orderService.pay(1L));
    }

    @Test
    void replaceItems_WithValidData_ReplacesOrderItems() {
        testOrder.addItem(testProduct1, 1);
        List<OrderService.ItemSpec> newItems = List.of(new OrderService.ItemSpec(2L, 3));

        when(orderDao.find(1L)).thenReturn(testOrder);
        when(productDao.find(2L)).thenReturn(testProduct2);
        when(orderDao.update(any(Order.class))).thenReturn(testOrder);

        Order result = orderService.replaceItems(1L, newItems);

        assertNotNull(result);
        verify(orderDao).update(any(Order.class));
    }

    @Test
    void replaceItems_WithInvalidAmount_ThrowsIllegalArgumentException() {
        List<OrderService.ItemSpec> items = List.of(new OrderService.ItemSpec(1L, 0));
        when(orderDao.find(1L)).thenReturn(testOrder);

        assertThrows(IllegalArgumentException.class,
                () -> orderService.replaceItems(1L, items));
    }

    @Test
    void delete_WithValidId_RemovesOrder() {
        testMember.getOrders().add(testOrder);
        when(orderDao.find(1L)).thenReturn(testOrder);

        orderService.delete(1L);

        verify(orderDao).remove(testOrder);
        assertTrue(testMember.getOrders().isEmpty());
    }

    @Test
    void delete_WithNullId_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> orderService.delete(null));
    }

    @Test
    void buyProduct_WithValidData_CreatesOrderAndDeductsCoins() {
        when(memberDao.find(1L)).thenReturn(testMember);

        Order result = orderService.buyProduct(testMember, testProduct1);

        assertNotNull(result);
        assertEquals(900.0, testMember.getProfile().getCoins());
        assertEquals(10, testMember.getProfile().getXp());
        assertEquals(1, result.getItems().size());
        verify(orderDao).persist(any(Order.class));
    }

    @Test
    void buyProduct_WithInsufficientCoins_ThrowsIllegalStateException() {
        testProfile.setCoins(50.0);
        when(memberDao.find(1L)).thenReturn(testMember);

        assertThrows(NotEnoughCoinsException.class,
                () -> orderService.buyProduct(testMember, testProduct1));
    }

    @Test
    void buyProduct_WithNonExistentMember_ThrowsIllegalArgumentException() {
        when(memberDao.find(1L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> orderService.buyProduct(testMember, testProduct1));
    }

    @Test
    void buyProduct_WithNullMember_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> orderService.buyProduct(null, testProduct1));
    }

    @Test
    void buyProduct_WithNullProduct_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> orderService.buyProduct(testMember, null));
    }
}