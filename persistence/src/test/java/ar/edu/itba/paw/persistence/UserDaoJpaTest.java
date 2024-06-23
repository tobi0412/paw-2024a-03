package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.User;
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
import java.util.Optional;

@Transactional
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class UserDaoJpaTest {

    private static final String NAME = "nameasdasd";
    private static final String LAST_NAME = "lastNameasdads";
    private static final String EMAIL = "email2asdasd@email.com";
    private static final String PASSWORD = "passwordasdads";
    private static final String PHONE = "12345678adas";

    private static final int EXISTING_ID = 4;
    private static final String EXISTING_EMAIL = "u@test.com";
    private static final String EXISTING_NAME = "User";
    private static final String EXISTING_LAST_NAME = "Test";
    private static final String EXISTING_PASSWORD = "1234";
    private static final String EXISTING_PHONE = "44444444";
    private static final boolean IS_CHEF = false;

    private static final String USERS_TABLE = "users";


    @PersistenceContext
    private EntityManager em;

    @Autowired
    private UserDaoJPA userDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;


    @Before
    public void setup(){
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Rollback
    @Test
    public void testGetById() {
        final Optional<User> user = userDao.findById(EXISTING_ID);

        Assert.assertTrue(user.isPresent());
        Assert.assertEquals(EXISTING_ID, user.get().getId());
    }

    @Rollback
    @Test
    public void testGetByEmail() {
        final Optional<User> user = userDao.findByMail(EXISTING_EMAIL);

        Assert.assertTrue(user.isPresent());
        Assert.assertEquals(EXISTING_EMAIL, user.get().getEmail());
    }

//    @Rollback
//    @Test
//    public void testRegister() {
//        User user = userDao.register(NAME, LAST_NAME, EMAIL, PASSWORD, PHONE);
//
//        em.flush();
//
//        Assert.assertNotNull(user);
//        Assert.assertEquals(NAME, user.getFirstName());
//        Assert.assertEquals(LAST_NAME , user.getLastName());
//        Assert.assertEquals(EMAIL, user.getEmail());
//        Assert.assertEquals(PASSWORD, user.getPassword());
//        Assert.assertEquals(PHONE, user.getPhoneNumber());
//        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, USERS_TABLE, String.format("email = '%s'", EMAIL)));
//    }

    @Rollback
    @Test
    public void testEmailAlreadyExists()  {
        userDao.register(NAME, LAST_NAME, EXISTING_EMAIL, PASSWORD, PHONE);

        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, USERS_TABLE, String.format("email = '%s'", EXISTING_EMAIL)));
    }

    @Rollback
    @Test
    public void testFindByMail() {
        final Optional<User> user = userDao.findByMail(EXISTING_EMAIL);

        Assert.assertTrue(user.isPresent());
        Assert.assertEquals(EXISTING_NAME, user.get().getFirstName());
        Assert.assertEquals(EXISTING_LAST_NAME, user.get().getLastName());
        Assert.assertEquals(EXISTING_PASSWORD, user.get().getPassword());
        Assert.assertEquals(EXISTING_PHONE, user.get().getPhoneNumber());
        Assert.assertEquals(IS_CHEF, user.get().isIsChef());
    }

}

