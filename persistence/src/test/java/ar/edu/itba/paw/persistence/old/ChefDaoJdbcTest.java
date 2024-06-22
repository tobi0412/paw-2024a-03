//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.Chef;
//import ar.edu.itba.paw.persistence.config.TestConfig;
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
//import java.util.List;
//import java.util.Optional;
//
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class ChefDaoJdbcTest {
//
//    @Autowired
//    private ChefDaoJdbc chefDao;
//
//    @Autowired
//    private DataSource ds;
//
//    private JdbcTemplate jdbcTemplate;
//
//    private static final int ID_USER = 1;
//    private static final int FK_NEIGHBORHOOD = 5;
//    private static final String ADDRESS = "ADDRESS";
//    private static final int FK_IMAGE = 1;
//    private static final String DESCRIPTION = "DESCRIPTION";
//    private static final int ID_USER2 = 2;
//
//    @Before
//    @After
//    public void setUp() {
//        this.jdbcTemplate = new JdbcTemplate(ds);
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "chef");
//    }
//
//    @Test
//    public void testFindChefById(){
//        // 1.precondiciones
//        chefDao.registerChef(2, FK_NEIGHBORHOOD, ADDRESS, FK_IMAGE, DESCRIPTION);
//
//        // 2.ejercito la clase under test
//        Optional<Chef> chef = chefDao.findChefById(ID_USER2);
//
//        // 3. postcondiciones
//        Assert.assertTrue(chef.isPresent());
//        Assert.assertEquals(ID_USER2, chef.get().getId());
//        Assert.assertEquals(ADDRESS, chef.get().getAddress());
//        Assert.assertEquals(FK_IMAGE, chef.get().getFkImage());
//        Assert.assertEquals(FK_NEIGHBORHOOD, chef.get().getFkNeighborhood());
//        Assert.assertEquals(DESCRIPTION, chef.get().getDescription());
//    }
//
//    @Test
//    public void testRegisterChef(){
//        // 1.precondiciones
//
//        // 2.ejercito la clase under test
//        chefDao.registerChef(ID_USER, FK_NEIGHBORHOOD, ADDRESS, FK_IMAGE, DESCRIPTION);
//
//        // 3. postcondiciones
//        Assert.assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "chef"));
//    }
//
//}
