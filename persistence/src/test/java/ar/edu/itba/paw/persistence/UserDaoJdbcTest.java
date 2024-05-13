package ar.edu.itba.paw.persistence;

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

import java.util.Optional;

import static org.junit.Assert.fail;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class UserDaoJdbcTest {

    @Autowired
    private UserDaoJdbc userDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    private static final String NAME = "NAME";
    private static final String SURNAME = "SURNAME";
    private static final String EMAIL = "EMAIL";
    private static final String PHONE = "44444444";
    private static final String PASSWORD = "PASSWORD";

    private static final String EMAIL2 = "EMAIL2";
    @Before
    public void setUp() {
        this.jdbcTemplate = new JdbcTemplate(ds);
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "users");
    }

    @Test
    public void testCreate(){
        // 1.precondiciones

        // 2.ejercito la clase under test
        userDao.register(NAME, SURNAME, EMAIL, PASSWORD, PHONE);
        User user = userDao.findByMail(EMAIL).orElse(null);

        // 3. postcondiciones
        Assert.assertNotNull(user);
        Assert.assertEquals(NAME, user.getFirstName());
        Assert.assertEquals(SURNAME, user.getLastName());
        Assert.assertEquals(EMAIL, user.getEmail());
        //Assert.assertEquals(PHONE, user.getPhoneNumber());
        Assert.assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
    }

    @Test
    public void testCreateTwo() {
        // 1. Precondiciones

        // 2.ejercito la clase under test
        userDao.register(NAME, SURNAME, EMAIL2, PASSWORD, PHONE);
        User user = userDao.findByMail(EMAIL2).orElse(null);

        // 3. postcondiciones
        Assert.assertNotNull(user);
        Assert.assertEquals(NAME, user.getFirstName());
        Assert.assertEquals(SURNAME, user.getLastName());
        Assert.assertEquals(EMAIL2, user.getEmail());
        //Assert.assertEquals(PHONE, user.getPhoneNumber());
        Assert.assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
    }

}
