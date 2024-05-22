//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.persistence.config.TestConfig;
//import org.junit.Assert;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
//import org.springframework.transaction.annotation.Transactional;
//
//import javax.persistence.EntityManager;
//import javax.persistence.PersistenceContext;
//
//@Transactional
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class UserDaoJpaTest {
//
//    private static final String NAME = "name";
//    private static final String LAST_NAME = "lastName";
//    private static final String EMAIL = "email";
//    private static final String PASSWORD = "password";
//    private static final String PHONE = "12345678";
//
//    @PersistenceContext
//    private EntityManager em;
//
//    @Autowired
//    private UserDaoJPA userDao;
//
//
//    @Test
//    public void testRegister() {
//        //1.Precondiciones
//
//        //2.ejercito la class under test
//
//        User user = userDao.register(NAME, LAST_NAME, EMAIL, PASSWORD, PHONE);
//        em.flush();
//
//        //3.postcondiciones
//        Assert.assertNotNull(user);
//        Assert.assertEquals("name", user.getFirstName());
//        Assert.assertEquals("lastName", user.getLastName());
//        Assert.assertEquals("email", user.getEmail());
//        Assert.assertEquals("password", user.getPassword());
//        Assert.assertEquals(12345678, user.getPhoneNumber());
//    }
//}
//
