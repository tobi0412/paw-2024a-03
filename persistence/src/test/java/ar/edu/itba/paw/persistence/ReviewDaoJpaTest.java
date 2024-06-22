//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.Chef;
//import ar.edu.itba.paw.models.Neighborhood;
//import ar.edu.itba.paw.models.Review;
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
//import java.time.LocalDateTime;
//
//@Transactional
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class ReviewDaoJpaTest {
//
//
//    private static final int RATING = 4;
//    private static final String COMMENT = "El mejor chef";
//
//    //    Estos dos de aca abajo estan mal
//    //    private static final Chef CHEF = new Chef("hola","hola","hola","11223344","hola",true,new Neighborhood("carlos",12),"hola",4,"hola",true,true,"hola", 3.0,3);
//    //    private static final User USER = new User("hola","hola","hola","11223344","hola",false);
//    private static final LocalDateTime DATE_TIME = LocalDateTime.now();
//
//    @PersistenceContext
//    private EntityManager em;
//
//    @Autowired
//    private ReviewDaoJPA reviewDao;
//
//    @Test
//    public void testRegister() {
//        //1.Precondiciones
//
//        //2.ejercito la class under test
//
////        Review review = reviewDao.create(RATING, COMMENT, CHEF,USER, DATE_TIME);
////        em.flush();
////
////        //3.postcondiciones
////        Assert.assertNotNull(review);
////        Assert.assertEquals("name", user.getFirstName());
////        Assert.assertEquals("lastName", user.getLastName());
////        Assert.assertEquals("email", user.getEmail());
////        Assert.assertEquals("password", user.getPassword());
////        Assert.assertEquals("12345678", user.getPhoneNumber());
//    }
//
//
//}
//
