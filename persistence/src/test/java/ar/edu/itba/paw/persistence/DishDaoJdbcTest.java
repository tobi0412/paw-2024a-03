//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.persistence.config.TestConfig;
//import ar.edu.itba.paw.models.Dish;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.test.jdbc.JdbcTestUtils;
//
//import javax.sql.DataSource;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class DishDaoJdbcTest {
//
//    @Autowired
//    private DishDaoJdbc dishDao;
//
//    @Autowired
//    private DataSource ds;
//
//    private JdbcTemplate jdbcTemplate;
//
//    private static final String NAME = "Name";
//    private static final int CATEGORY = 1;
//    private static final String DESCRIPTION = "This is a description for testing.";
//    private static final int STOCK = 5;
//    private static final boolean STATUS = true;
//    private static final Double  PRICE = 400.5;
//    private static final int STEP = 1;
//    private static final String MAIL = "mail@mail.com";
//    private static final String PHONE = "44447777";
//    private static final long NEIGHBORHOOD = 1;
//    private static final int IMAGE  = 1;
//    private static final int DNI = 40111222;
//    private static final int USER_ID = 1;
//
//    @Before
//    public void setUp() {
//        this.jdbcTemplate = new JdbcTemplate(ds);
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "dish");
//    }
//
//    @Test
//    public void testCreateDish() {
//        //1. precondiciones
//
//        //2. ejercito clase under test
//        Dish dish = dishDao.create(NAME, CATEGORY, DESCRIPTION, STOCK, STATUS, PRICE, STEP, IMAGE, USER_ID);
//
//        //3.postcondiciones
//        Assert.assertNotNull(dish);
//        Assert.assertEquals(NAME, dish.getName());
//        Assert.assertEquals(CATEGORY, dish.getFkCategory());
//        Assert.assertEquals(DESCRIPTION, dish.getDescription());
//        Assert.assertEquals(STOCK, dish.getStock());
//        Assert.assertEquals(STATUS, dish.isStatus());
//        Assert.assertEquals(PRICE, dish.getPrice());
//        Assert.assertEquals(STEP, dish.getFkStep());
//        Assert.assertEquals(IMAGE, dish.getFkImage());
//        Assert.assertEquals(USER_ID, dish.getFkUser());
//        Assert.assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "dish"));
//    }
//
//}
