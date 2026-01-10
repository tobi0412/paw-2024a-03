package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Transactional
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class OrderDaoJpaTest {

    // PRIMERA ORDEN
    private static final int EXISTING_ORDER_ID1 = 1;
    private static final int EXISTING_USER_ID1 = 2;
    private static final LocalDateTime EXISTING_DATE1 = LocalDateTime.of(2024, 1, 1, 0, 0, 0);
    private static final int EXISTING_CHEF_ID1 = 4;
    private static final boolean PAID1 = true;
    private static final boolean CONFIRMED1 = true;
    private static final int EXISTING_IMAGE_PAYMENT_FK1 = 1;
    private static final boolean RATED1 = false;

    // SEGUNDA ORDEN
    private static final int EXISTING_ORDER_ID2 = 2;
    private static final int EXISTING_USER_ID2 = 2;
    private static final LocalDateTime EXISTING_DATE2 = LocalDateTime.of(2024, 1, 1, 0, 0, 0);
    private static final int EXISTING_CHEF_ID2 = 4;
    private static final int EXISTING_CODE_PAYMENT_FK2 = 4;
    private static final int EXISTING_METHOD_PAYMENT_FK2 = 4;
    private static final boolean PAID2 = true;
    private static final boolean CONFIRMED2 = true;
    private static final int EXISTING_IMAGE_PAYMENT_FK2 = 1;
    private static final boolean RATED2 = false;

    private static final String ORDERS_TABLE = "orders";

    @Autowired
    private OrderDaoJPA orderDao;

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setup() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    @Rollback
    public void testGetOrderById() {
        Optional<Order> optOrder = orderDao.getOrderById(EXISTING_ORDER_ID1);
        Order order = optOrder.orElse(null);

        Assert.assertNotNull(order);
        Assert.assertEquals(EXISTING_ORDER_ID1, order.getIdOrder());
        Assert.assertEquals(EXISTING_USER_ID1, order.getUser().getId());
        Assert.assertEquals(EXISTING_DATE1, order.getDate());
        Assert.assertEquals(EXISTING_CHEF_ID1, order.getChef().getId());
        Assert.assertEquals(PAID1, order.isPaid());
        Assert.assertEquals(CONFIRMED1, order.isConfirmed());
        Assert.assertEquals(RATED1, order.isRated());

        Optional<Order> optOrder2 = orderDao.getOrderById(EXISTING_ORDER_ID2);
        Order order2 = optOrder2.orElse(null);

        Assert.assertNotNull(order);
        Assert.assertEquals(EXISTING_ORDER_ID2, order2.getIdOrder());
        Assert.assertEquals(EXISTING_USER_ID2, order2.getUser().getId());
        Assert.assertEquals(EXISTING_DATE2, order2.getDate());
        Assert.assertEquals(EXISTING_CHEF_ID2, order2.getChef().getId());
        Assert.assertEquals(PAID2, order2.isPaid());
        Assert.assertEquals(CONFIRMED2, order2.isConfirmed());
        Assert.assertEquals(RATED2, order2.isRated());
    }

    // ==================== TESTS DE ESCRITURA ====================

    @Test
    @Rollback
    public void testUpdatePaymentStatus() {
        // 1. Precondiciones - verificar que la orden existe usando EntityManager directamente
        Order orderBefore = em.find(Order.class, EXISTING_ORDER_ID1);
        Assert.assertNotNull(orderBefore);

        // 2. Ejercitar el método - cambiar a READY_FOR_PICKUP
        orderDao.updatePaymentStatus(EXISTING_ORDER_ID1, OrderStatus.READY_FOR_PICKUP);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Order orderAfter = em.find(Order.class, EXISTING_ORDER_ID1);
        Assert.assertNotNull(orderAfter);
        Assert.assertEquals(OrderStatus.READY_FOR_PICKUP, orderAfter.getStatus());
    }

    @Test
    @Rollback
    public void testUpdatePaymentStatusToPaymentMade() {
        // 1. Precondiciones - usar SQL directo para establecer el estado inicial (no usar el método bajo test)
        jdbcTemplate.update(
            "UPDATE orders SET fk_code_payment = ?, paid = ? WHERE id_order = ?",
            OrderStatus.PENDING_PAYMENT.getCode(), false, EXISTING_ORDER_ID1
        );
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 2. Ejercitar el método - marcar como pago realizado
        orderDao.updatePaymentStatus(EXISTING_ORDER_ID1, OrderStatus.PAYMENT_MADE);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Order orderAfter = em.find(Order.class, EXISTING_ORDER_ID1);
        Assert.assertNotNull(orderAfter);
        Assert.assertEquals(OrderStatus.PAYMENT_MADE, orderAfter.getStatus());
        Assert.assertTrue(orderAfter.isPaid());
    }

    @Test
    @Rollback
    public void testUploadPaymentReceipt() {
        // 1. Precondiciones - verificar que la orden existe usando EntityManager directamente
        Order orderBefore = em.find(Order.class, EXISTING_ORDER_ID1);
        Assert.assertNotNull(orderBefore);
        
        int newImageId = 2;

        // 2. Ejercitar el método
        Order order = orderDao.uploadPaymentReceipt(EXISTING_ORDER_ID1, newImageId);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Assert.assertNotNull(order);
        Assert.assertEquals(OrderStatus.PENDING_PAYMENT, order.getStatus());
        Assert.assertFalse(order.isPaid());

        Order orderAfter = em.find(Order.class, EXISTING_ORDER_ID1);
        Assert.assertNotNull(orderAfter);
        Assert.assertEquals(Integer.valueOf(newImageId), orderAfter.getFkImagePayment());
    }

    @Test
    @Rollback
    public void testRejectPayment() {
        // 1. Precondiciones - establecer estado inicial con imagen de pago usando SQL directo
        jdbcTemplate.update(
            "UPDATE orders SET fk_code_payment = ?, paid = ?, fk_image_payment = ? WHERE id_order = ?",
            OrderStatus.PENDING_PAYMENT.getCode(), false, 1, EXISTING_ORDER_ID1
        );
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 2. Ejercitar el método
        orderDao.rejectPayment(EXISTING_ORDER_ID1);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Order orderAfter = em.find(Order.class, EXISTING_ORDER_ID1);
        Assert.assertNotNull(orderAfter);
        Assert.assertEquals(OrderStatus.PENDING_PAYMENT, orderAfter.getStatus());
        Assert.assertFalse(orderAfter.isPaid());
        Assert.assertNull(orderAfter.getFkImagePayment());
    }

    @Test
    @Rollback
    public void testSetRated() {
        // 1. Precondiciones - establecer rated=false usando SQL directo y obtener entidad con EntityManager
        jdbcTemplate.update(
            "UPDATE orders SET rated = ? WHERE id_order = ?",
            false, EXISTING_ORDER_ID1
        );
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD
        
        Order orderBefore = em.find(Order.class, EXISTING_ORDER_ID1);
        Assert.assertNotNull(orderBefore);
        Assert.assertFalse(orderBefore.isRated());

        // 2. Ejercitar el método
        orderDao.setRated(orderBefore);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Order orderAfter = em.find(Order.class, EXISTING_ORDER_ID1);
        Assert.assertNotNull(orderAfter);
        Assert.assertTrue(orderAfter.isRated());
    }

    @Test
    @Rollback
    public void testGetOrdersFromChefByStatus() {
        // 1. Precondiciones
        Chef chef = em.find(Chef.class, EXISTING_CHEF_ID1);

        // 2. Ejercitar el método
        List<Order> orders = orderDao.getOrdersFromChefByStatus(chef, OrderStatus.PAYMENT_MADE, 1, 10);

        // 3. Postcondiciones
        Assert.assertNotNull(orders);
        // Las órdenes existentes tienen status PAYMENT_MADE (código 4)
        Assert.assertFalse(orders.isEmpty());
    }

    @Test
    @Rollback
    public void testGetTotalSalesCount() {
        // 1. Precondiciones
        Chef chef = em.find(Chef.class, EXISTING_CHEF_ID1);

        // 2. Ejercitar el método
        long count = orderDao.getTotalSalesCount(chef);

        // 3. Postcondiciones
        Assert.assertTrue(count >= 2); // Hay al menos 2 órdenes en los datos de prueba
    }

    @Test
    @Rollback
    public void testGetTotalOrdersCount() {
        // 1. Precondiciones
        User user = em.find(User.class, EXISTING_USER_ID1);

        // 2. Ejercitar el método
        long count = orderDao.getTotalOrdersCount(user);

        // 3. Postcondiciones
        Assert.assertTrue(count >= 2); // El usuario tiene al menos 2 órdenes
    }
}
