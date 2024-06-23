package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Assert;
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
public class ChefDaoJpaTest {

    private static final int ID_USER = 4;
    private static final int FK_NEIGHBORHOOD = 5;
    private static final String ADDRESS = "ADDRESS";
    private static final int FK_IMAGE = 1;
    private static final String DESCRIPTION = "DESCRIPTION";
    private static final int ID_USER2 = 2;
    private static final String CBU = "1234567890123456789012";

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private ChefDaoJPA chefDao;


    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

//    @Rollback
//    @Test
//    public void testRegisterChef() {
//        User user = InstanceProvider.getUser();
//        Neighborhood neighborhood = InstanceProvider.getNeighborhood();
//
//        chefDao.registerChef(user, neighborhood, ADDRESS, FK_IMAGE, DESCRIPTION, true, true, CBU);
//
//        em.flush();
//
//        Assert.assertEquals(1, JdbcTestUtils.countRowsInTableWhere(jdbcTemplate, "chef", "user_id = 1"));
//    }

    @Rollback
    @Test
    public void testFindChefById() {
        Optional<Chef> chef = chefDao.findChefById(ID_USER);

        Assert.assertTrue(chef.isPresent());
        Assert.assertEquals(ID_USER, chef.get().getId());
        Assert.assertEquals(ADDRESS, chef.get().getAddress());
        Assert.assertEquals(FK_IMAGE, chef.get().getFkImage());
        Assert.assertEquals(DESCRIPTION, chef.get().getDescription());
    }

}

