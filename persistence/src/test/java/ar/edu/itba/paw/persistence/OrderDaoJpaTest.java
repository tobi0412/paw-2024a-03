package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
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
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.Optional;

@Transactional
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class OrderDaoJpaTest {

    // PRIMERA ORDEN
    private static final int EXISTING_ORDER_ID1 = 1;
    private static final int EXISTING_USER_ID1 = 2;
    private static final LocalDateTime EXISTING_DATE1 =LocalDateTime.of(2024, 1, 1, 0, 0, 0);
    private static final int EXISTING_CHEF_ID1 = 4;
    private static final boolean PAID1 = true;
    private static final boolean CONFIRMED1 = true;
    private static final int EXISTING_IMAGE_PAYMENT_FK1 = 1;
    private static final boolean RATED1 = false;

    // SEGUNDA ORDEN
    private static final int EXISTING_ORDER_ID2 = 2;
    private static final int EXISTING_USER_ID2 = 2;
    private static final LocalDateTime EXISTING_DATE2 =LocalDateTime.of(2024, 1, 1, 0, 0, 0);
    private static final int EXISTING_CHEF_ID2 = 4;
    private static final int EXISTING_CODE_PAYMENT_FK2 = 4;
    private static final int EXISTING_METHOD_PAYMENT_FK2 = 4;
    private static final boolean PAID2 = true;
    private static final boolean CONFIRMED2 = true;
    private static final int EXISTING_IMAGE_PAYMENT_FK2 = 1;
    private static final boolean RATED2 = false;


    @Autowired
    private OrderDaoJPA orderDao;

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setup(){
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    @Rollback
    public void testGetOrderById(){
        Optional<Order> optOrder = orderDao.getOrderById(EXISTING_ORDER_ID1);
        Order order = optOrder.orElse(null);


        Assert.assertNotNull(order);
        Assert.assertEquals(EXISTING_ORDER_ID1, order.getIdOrder());
        Assert.assertEquals(EXISTING_USER_ID1, order.getUser().getId());
        Assert.assertEquals(EXISTING_DATE1, order.getDate());
        Assert.assertEquals(EXISTING_CHEF_ID1, order.getChef().getId());
        Assert.assertEquals(PAID1, order.isPaid());
        Assert.assertEquals(CONFIRMED1, order.isConfirmed());
        Assert.assertEquals(EXISTING_IMAGE_PAYMENT_FK1, order.getDate());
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
        Assert.assertEquals(EXISTING_IMAGE_PAYMENT_FK2, order2.getDate());
        Assert.assertEquals(RATED2, order2.isRated());
    }



}

