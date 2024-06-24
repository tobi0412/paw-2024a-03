package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Dish;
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
import java.util.List;
import java.util.Optional;

@Transactional
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class DishDaoJpaTest {

    private static final int EXISTING_DISH_ID = 1;
    private static final int EXISTING_CHEF_ID = 4;
    private static final String EXISTING_NAME = "Dish1";
    private static final String EXISTING_DESCRIPTION = "Description1";
    private static final double EXISTING_PRICE = 100.0;
    private static final int EXISTING_FK_IMAGE = 1;
    private static final boolean EXISTING_AVAILABLE = true;
    private static final int EXISTING_STOCK = 10;



    @PersistenceContext
    private EntityManager em;

    @Autowired
    private DishDaoJPA dishDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setup(){
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    @Rollback
    public void testGetDishById(){
        Optional<Dish> dish = dishDao.getDishById(EXISTING_DISH_ID);

        Assert.assertNotNull(dish);
        Assert.assertEquals(EXISTING_DISH_ID, dish.get().getId());
        Assert.assertEquals(EXISTING_CHEF_ID, dish.get().getChef().getId());
        Assert.assertEquals(EXISTING_NAME, dish.get().getName());
        Assert.assertEquals(EXISTING_DESCRIPTION, dish.get().getDescription());
        Assert.assertEquals(EXISTING_PRICE, dish.get().getPrice(), 0.0);
        Assert.assertEquals(EXISTING_FK_IMAGE, dish.get().getFkImage());
        Assert.assertEquals(EXISTING_AVAILABLE, dish.get().isStatus());
        Assert.assertEquals(EXISTING_STOCK, dish.get().getStock());
    }

    @Test
    @Rollback
    public void testGetDishByName(){

        List<Dish> dish = dishDao.searchDishesByName(EXISTING_NAME);

        Assert.assertNotNull(dish);
        Assert.assertEquals(EXISTING_DISH_ID, dish.getFirst().getId());
        Assert.assertEquals(EXISTING_CHEF_ID, dish.getFirst().getChef().getId());
        Assert.assertEquals(EXISTING_NAME, dish.getFirst().getName());
        Assert.assertEquals(EXISTING_DESCRIPTION, dish.getFirst().getDescription());
        Assert.assertEquals(EXISTING_PRICE, dish.getFirst().getPrice(), 0.0);
        Assert.assertEquals(EXISTING_FK_IMAGE, dish.getFirst().getFkImage());
        Assert.assertEquals(EXISTING_AVAILABLE, dish.getFirst().isStatus());
        Assert.assertEquals(EXISTING_STOCK, dish.getFirst().getStock());
    }

    @Test
    @Rollback
    public void testGetDishByNameNotFound(){

        List<Dish> dish = dishDao.searchDishesByName("NotExisting");

        Assert.assertNotNull(dish);
        Assert.assertTrue(dish.isEmpty());
    }


}

