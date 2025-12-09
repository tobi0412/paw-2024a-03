package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;

@RunWith(MockitoJUnitRunner.class)
public class OrderServiceImplTest {

    @Mock
    private OrderDao orderDao;

    @Mock
    private OrderDetailsService orderDetailsService;

    @Mock
    private EmailService emailService;

    @Mock
    private DishService dishService;

    @Mock
    private ImageService imageService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private static final int ORDER_ID = 1;
    private static final int USER_ID = 1;
    private static final int CHEF_ID = 2;
    private static final LocalDateTime DATE = LocalDateTime.now();

    @Mock
    private User user;
    @Mock
    private Chef chef;
    @Mock
    private Order order;

    @Test
    public void testCreate() {
        Mockito.when(user.getId()).thenReturn(USER_ID);
        Mockito.when(chef.getId()).thenReturn(CHEF_ID);
        Mockito.when(orderDao.create(any(User.class), any(Chef.class), any(LocalDateTime.class))).thenReturn(order);

        int[] dishIds = new int[] { 1 };
        int[] quantities = new int[] { 1 };

        Order result = orderService.create(user, chef, DATE, dishIds, quantities);

        Assert.assertNotNull(result);
        Assert.assertEquals(order, result);
        Mockito.verify(orderDao).create(user, chef, DATE);
        Mockito.verify(orderDetailsService).create(order, dishIds, quantities);
    }

    @Test
    public void testGetOrders() {
        List<Order> orders = Collections.singletonList(order);
        Mockito.when(orderDao.getOrders(any(User.class), anyInt(), anyInt())).thenReturn(orders);

        List<Order> result = orderService.getOrders(user, 1, 10);

        Assert.assertNotNull(result);
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(order, result.get(0));
        Assert.assertEquals(order, result.get(0));
    }
}
