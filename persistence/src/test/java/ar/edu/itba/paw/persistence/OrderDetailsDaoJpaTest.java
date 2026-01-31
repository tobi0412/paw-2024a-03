package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderDetails;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.util.List;

@Transactional
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class OrderDetailsDaoJpaTest {

    private static final String ORDER_DETAILS_TABLE = "order_detail";
    private static final int EXISTING_ORDER_ID = 1;
    private static final int EXISTING_DISH_ID = 1;
    private static final int EXISTING_DISH_ID2 = 2;

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Autowired
    private OrderDetailsDaoJPA orderDetailsDao;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    //    Unitario
    @Test
    @Rollback
    public void testGetOrderDetail() {
        List<OrderDetails> orders = orderDetailsDao.getOrderDetails(EXISTING_ORDER_ID);

        Assert.assertNotNull(orders);
        Assert.assertFalse(orders.isEmpty());
    }

    // ==================== TESTS DE ESCRITURA ====================

    //    Unitario
    @Test
    @Rollback
    public void testCreateOrderDetail() {
        // 1. Precondiciones
        int rows = JdbcTestUtils.countRowsInTable(jdbcTemplate, ORDER_DETAILS_TABLE);
        Order order = em.find(Order.class, EXISTING_ORDER_ID);
        Dish dish = em.find(Dish.class, EXISTING_DISH_ID2); // Usar dish2 para no duplicar el detalle existente
        int quantity = 3;

        // 2. Ejercitar el método
        OrderDetails orderDetails = orderDetailsDao.create(order, dish, quantity);
        em.flush();

        // 3. Postcondiciones
        Assert.assertNotNull(orderDetails);
        Assert.assertEquals(EXISTING_ORDER_ID, orderDetails.getOrder().getIdOrder());
        Assert.assertEquals(EXISTING_DISH_ID2, orderDetails.getDish().getId());
        Assert.assertEquals(quantity, orderDetails.getQuantity());
        Assert.assertEquals(rows + 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, ORDER_DETAILS_TABLE));
    }

    //    Unitario
    @Test
    @Rollback
    public void testCreateMultipleOrderDetails() {
        // 1. Precondiciones - use order 2 since order 1 already has dish 1
        int rows = JdbcTestUtils.countRowsInTable(jdbcTemplate, ORDER_DETAILS_TABLE);
        Order order = em.find(Order.class, 2); // Order 2 has dish 2 but not dish 1
        Dish dish1 = em.find(Dish.class, EXISTING_DISH_ID);
        Dish[] dishes = { dish1 }; // Only add dish 1 which doesn't exist in order 2
        int[] quantities = { 5 };

        // 2. Ejercitar el método
        orderDetailsDao.create(order, dishes, quantities);
        em.flush();

        // 3. Postcondiciones
        Assert.assertEquals(rows + 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, ORDER_DETAILS_TABLE));

        // Verificar que los detalles se pueden recuperar
        List<OrderDetails> details = orderDetailsDao.getOrderDetails(2);
        Assert.assertNotNull(details);
        Assert.assertTrue(details.size() >= 2);
    }

    //    Unitario
    @Test
    @Rollback
    public void testGetOrderDetailsContent() {
        // 1. Precondiciones
        Order order = em.find(Order.class, EXISTING_ORDER_ID);

        // 2. Ejercitar el método
        List<OrderDetails> details = orderDetailsDao.getOrderDetails(EXISTING_ORDER_ID);

        // 3. Postcondiciones
        Assert.assertNotNull(details);
        Assert.assertFalse(details.isEmpty());

        // Verificar que cada detalle tiene la información correcta
        for (OrderDetails detail : details) {
            Assert.assertNotNull(detail.getDish());
            Assert.assertTrue(detail.getQuantity() > 0);
            Assert.assertEquals(EXISTING_ORDER_ID, detail.getOrder().getIdOrder());
        }
    }
}
