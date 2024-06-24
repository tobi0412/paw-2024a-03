package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.Review;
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
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;

@Transactional
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class ReviewDaoJpaTest {

    private static final int ID_CHEF = 1;
    private static final int ID_USER = 2;
    private static final int RATING = 5;
    private static final String COMMENT = "Excelente";

    private static final LocalDateTime DATE_TIME = LocalDateTime.now();

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private ReviewDaoJPA reviewDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setup(){
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Rollback
    @Test
    public void testGetReviewsByChef(){
        Chef chef = InstanceProvider.getChef();

        List<Review> reviews = reviewDao.getReviewsByChef(chef, 0, 1);

        Assert.assertNotNull(reviews);
        Assert.assertFalse(reviews.isEmpty());
        Assert.assertEquals(reviews.size(), 1);
    }
}

