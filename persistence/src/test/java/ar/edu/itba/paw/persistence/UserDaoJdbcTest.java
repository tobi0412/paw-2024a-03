//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.persistence.config.TestConfig;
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
//import java.util.Optional;
//
//import static org.junit.Assert.fail;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class UserDaoJdbcTest {
//
//    @Autowired
//    private UserDaoJdbc userDao;
//
//    @Autowired
//    private DataSource ds;
//
//    private JdbcTemplate jdbcTemplate;
//
//    private static final String NAME = "NAME";
//    private static final String SURNAME = "SURNAME";
//    private static final String EMAIL = "EMAIL";
//    private static final String PHONE = "44444444";
//    private static final String PASSWORD = "PASSWORD";
//
//    private static final String EMAIL2 = "EMAIL2";
//
//    @Before
//    public void setUp() {
//        this.jdbcTemplate = new JdbcTemplate(ds);
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "users");
//    }
//
//    @Test
//    public void testCreate(){
//        // 1.precondiciones
//
//        // 2.ejercito la clase under test
//        User user = userDao.register(NAME, SURNAME, EMAIL, PASSWORD, PHONE);
//
//
//        // 3. postcondiciones
//        Assert.assertNotNull(user);
//        Assert.assertEquals(NAME, user.getFirstName());
//        Assert.assertEquals(SURNAME, user.getLastName());
//        Assert.assertEquals(EMAIL, user.getEmail());
//        //Assert.assertEquals(PHONE, user.getPhoneNumber());
//        Assert.assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
//    }
//
//    @Test
//    public void testCreateTwo() {
//        // 1. Precondiciones
//
//        // 2.ejercito la clase under test
//        User user = userDao.register(NAME, SURNAME, EMAIL2, PASSWORD, PHONE);
//
//        // 3. postcondiciones
//        Assert.assertNotNull(user);
//        Assert.assertEquals(NAME, user.getFirstName());
//        Assert.assertEquals(SURNAME, user.getLastName());
//        Assert.assertEquals(EMAIL2, user.getEmail());
//        //Assert.assertEquals(PHONE, user.getPhoneNumber());
//        Assert.assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
//    }
//
//    @Test
//    public void testFindById() {
//        // 1. Precondiciones
//        User user = userDao.register(NAME, SURNAME, EMAIL, PASSWORD, PHONE);
//
//        // 2. Ejercito la clase under test
//        Optional<User> user2 = userDao.findById(user.getId());
//
//        // 3. Postcondiciones
//        Assert.assertTrue(user2.isPresent());
//        Assert.assertEquals(user.getId(), user2.get().getId());
//        Assert.assertEquals(user.getFirstName(), user2.get().getFirstName());
//        Assert.assertEquals(user.getLastName(), user2.get().getLastName());
//        Assert.assertEquals(user.getEmail(), user2.get().getEmail());
//        Assert.assertEquals(user.getPhoneNumber(), user2.get().getPhoneNumber());
//    }
//
//    @Test
//    public void testFindByMail(){
//        // 1. Precondiciones
//        User user = userDao.register(NAME, SURNAME, EMAIL, PASSWORD, PHONE);
//
//        // 2. Ejercito la clase under test
//        Optional<User> user2 = userDao.findByMail(EMAIL);
//
//        // 3. Postcondiciones
//        Assert.assertTrue(user2.isPresent());
//        Assert.assertEquals(user.getId(), user2.get().getId());
//        Assert.assertEquals(user.getFirstName(), user2.get().getFirstName());
//        Assert.assertEquals(user.getLastName(), user2.get().getLastName());
//        Assert.assertEquals(user.getEmail(), user2.get().getEmail());
//        Assert.assertEquals(user.getPhoneNumber(), user2.get().getPhoneNumber());
//    }
//
//    @Test
//    public void testSetIsChef(){
//        // 1. Precondiciones
//        User user = userDao.register(NAME, SURNAME, EMAIL, PASSWORD, PHONE);
//
//        // 2. Ejercito la clase under test
//        userDao.setIsChef(user.getId());
//
//        // 3. Postcondiciones
//        Optional<User> user2 = userDao.findById(user.getId());
//        Assert.assertTrue(user2.get().isIsChef());
//    }
//
//    @Test
//    public void testMailAvailable(){
//        // 1. Precondiciones
//        userDao.register(NAME, SURNAME, EMAIL, PASSWORD, PHONE);
//
//        // 2. Ejercito la clase under test
//        boolean available = userDao.mailAvailable(EMAIL);
//
//        // 3. Postcondiciones
//        Assert.assertFalse(available);
//    }
//
//    @Test
//    public void testChangePassword(){
//        // 1. Precondiciones
//        User user = userDao.register(NAME, SURNAME, EMAIL, PASSWORD, PHONE);
//
//        // 2. Ejercito la clase under test
//        userDao.changePassword(EMAIL, "NEWPASSWORD");
//
//        // 3. Postcondiciones
//        Optional<User> user2 = userDao.findByMail(EMAIL);
//        Assert.assertEquals("NEWPASSWORD", user2.get().getPassword());
//    }
//
//    @Test
//    public void testGetUsername(){
//        // 1. Precondiciones
//        User user = userDao.register(NAME, SURNAME, EMAIL, PASSWORD, PHONE);
//
//        // 2. Ejercito la clase under test
//        String username = userDao.getUserName(user.getId());
//
//        // 3. Postcondiciones
//        Assert.assertEquals(NAME + " " + SURNAME, username);
//    }
//}
