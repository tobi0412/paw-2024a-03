//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.persistence.config.TestConfig;
//import ar.edu.itba.paw.models.Dish;
//import org.junit.After;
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
//import java.util.Optional;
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
//    private static final int CATEGORY = 7;
//    private static final String DESCRIPTION = "This is a description for testing.";
//    private static final int STOCK = 5;
//    private static final boolean STATUS = true;
//    private static final Double  PRICE = 400.5;
//    private static final int STEP = 1;
//    private static final String MAIL = "mail@mail.com";
//    private static final String PHONE = "44447777";
//    private static final long NEIGHBORHOOD = 6;
//    private static final int IMAGE  = 1;
//    private static final int DNI = 40111222;
//    private static final int USER_ID = 1;
//
//    @Before
//    @After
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
//    @Test
//    public void testGetDishById(){
//        //1. precondiciones
//        Dish dish = dishDao.create(NAME, CATEGORY, DESCRIPTION, STOCK, STATUS, PRICE, STEP, IMAGE, USER_ID);
//        //2. ejercito clase under test
//        Optional<Dish> dish2 = dishDao.getDishById(dish.getId());
//        //3.postcondiciones
//        Assert.assertTrue(dish2.isPresent());
//        Assert.assertEquals(dish.getId(), dish2.get().getId());
//        Assert.assertEquals(dish.getName(), dish2.get().getName());
//        Assert.assertEquals(dish.getFkCategory(), dish2.get().getFkCategory());
//        Assert.assertEquals(dish.getDescription(), dish2.get().getDescription());
//        Assert.assertEquals(dish.getStock(), dish2.get().getStock());
//        Assert.assertEquals(dish.isStatus(), dish2.get().isStatus());
//        Assert.assertEquals(dish.getPrice(), dish2.get().getPrice());
//        Assert.assertEquals(dish.getFkStep(), dish2.get().getFkStep());
//        Assert.assertEquals(dish.getFkImage(), dish2.get().getFkImage());
//        Assert.assertEquals(dish.getFkUser(), dish2.get().getFkUser());
//    }
//
//    @Test
//    public void testSetAvailability(){
//        //1. precondiciones
//        Dish dish = dishDao.create(NAME, CATEGORY, DESCRIPTION, STOCK, STATUS, PRICE, STEP, IMAGE, USER_ID);
//        //2. ejercito clase under test
//        dishDao.setAvailability(dish.getId(), false);
//        //3.postcondiciones
//        Optional<Dish> dish2 = dishDao.getDishById(dish.getId());
//        Assert.assertTrue(dish2.isPresent());
//        Assert.assertFalse(dish2.get().isStatus());
//    }
//
//    @Test
//    public void testDecreaseStock(){
//        //1. precondiciones
//        Dish dish = dishDao.create(NAME, CATEGORY, DESCRIPTION, STOCK, STATUS, PRICE, STEP, IMAGE, USER_ID);
//        //2. ejercito clase under test
//        dishDao.decreaseStock(dish.getId(), 2);
//        //3.postcondiciones
//        Optional<Dish> dish2 = dishDao.getDishById(dish.getId());
//        Assert.assertTrue(dish2.isPresent());
//        Assert.assertEquals(STOCK-2, dish2.get().getStock());
//    }
//
//    @Test
//    public void testIncreaseStock(){
//        //1. precondiciones
//        Dish dish = dishDao.create(NAME, CATEGORY, DESCRIPTION, STOCK, STATUS, PRICE, STEP, IMAGE, USER_ID);
//        //2. ejercito clase under test
//        dishDao.increaseStock(dish.getId(), 2);
//        //3.postcondiciones
//        Optional<Dish> dish2 = dishDao.getDishById(dish.getId());
//        Assert.assertTrue(dish2.isPresent());
//        Assert.assertEquals(STOCK+2, dish2.get().getStock());
//    }
//}
