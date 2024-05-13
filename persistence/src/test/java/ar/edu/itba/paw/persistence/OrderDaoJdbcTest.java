package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.Optional;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class OrderDaoJdbcTest {

    @Autowired
    private OrderDaoJdbc orderDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    private static final int ORDER_ID = 1;
    private static final int USER_ID = 1;
    private static final int CHEF_IF = 2;
    private static final Timestamp TIME = new Timestamp(System.currentTimeMillis());


    @Before
    public void setUp() {
        this.jdbcTemplate = new JdbcTemplate(ds);
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "orders");
    }


    @Test
    public void testCreateOrder() {
        //1. precondiciones

        //2. ejercito clase under test
        Order order = orderDao.create(USER_ID,CHEF_IF,TIME);

        //3.postcondiciones
        Assert.assertNotNull(order);

        Assert.assertEquals(USER_ID, order.getUser());
        Assert.assertEquals(CHEF_IF, order.getChef());
        Assert.assertEquals(TIME,order.getDate());

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "orders"));
    }

    @Test
    public void testGetOrderById(){
        //Esta testeado de arriba
        Order order = orderDao.create(USER_ID,CHEF_IF,TIME);

        Optional<Order> optOrder = orderDao.getOrderById(order.getIdOrder());

        Assert.assertTrue(optOrder.isPresent());

        Order finalOrder = optOrder.get();

        Assert.assertEquals(USER_ID, finalOrder.getUser());
        Assert.assertEquals(CHEF_IF, finalOrder.getChef());
        Assert.assertEquals(TIME,finalOrder.getDate());

    }


}
