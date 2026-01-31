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
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Step;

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

    // Constantes para tests de escritura
    private static final String NEW_DISH_NAME = "NuevoPlatoTest";
    private static final String NEW_DISH_DESCRIPTION = "Descripción del nuevo plato";
    private static final double NEW_DISH_PRICE = 250.0;
    private static final int NEW_DISH_STOCK = 15;
    private static final int EXISTING_CATEGORY_ID = 5;

    private static final String DISHES_TABLE = "dish";

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private DishDaoJPA dishDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setup() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    //    Unitario
    @Test
    @Rollback
    public void testGetDishById() {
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
    //    Unitario
    @Test
    @Rollback
    public void testGetDishByName() {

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
    //    Unitario
    @Test
    @Rollback
    public void testGetDishByNameNotFound() {

        List<Dish> dish = dishDao.searchDishesByName("NotExisting");

        Assert.assertNotNull(dish);
        Assert.assertTrue(dish.isEmpty());
    }

    // ==================== TESTS DE ESCRITURA ====================
//    Unitario
    @Test
    @Rollback
    public void testSetAvailability() {
        // 1. Precondiciones - establecer status=true usando SQL directo y verificar con EntityManager
        jdbcTemplate.update(
            "UPDATE dish SET status = ? WHERE id_dish = ?",
            true, EXISTING_DISH_ID
        );
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD
        
        Dish dishBefore = em.find(Dish.class, EXISTING_DISH_ID);
        Assert.assertNotNull(dishBefore);
        Assert.assertTrue(dishBefore.isStatus());

        // 2. Ejercitar el método - deshabilitar
        dishDao.setAvailability(EXISTING_DISH_ID, false);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Dish dishAfter = em.find(Dish.class, EXISTING_DISH_ID);
        Assert.assertNotNull(dishAfter);
        Assert.assertFalse(dishAfter.isStatus());
    }
    //    Unitario
    @Test
    @Rollback
    public void testIncreaseStock() {
        // 1. Precondiciones - establecer stock inicial usando SQL directo
        jdbcTemplate.update(
            "UPDATE dish SET stock = ? WHERE id_dish = ?",
            EXISTING_STOCK, EXISTING_DISH_ID
        );
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD
        
        int increaseAmount = 5;
        int expectedStock = EXISTING_STOCK + increaseAmount;

        // 2. Ejercitar el método
        int newStock = dishDao.increaseStock(EXISTING_DISH_ID, increaseAmount);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Assert.assertEquals(expectedStock, newStock);
        Dish dish = em.find(Dish.class, EXISTING_DISH_ID);
        Assert.assertNotNull(dish);
        Assert.assertEquals(expectedStock, dish.getStock());
    }
    //    Unitario
    @Test
    @Rollback
    public void testDecreaseStock() {
        // 1. Precondiciones - establecer stock inicial usando SQL directo
        jdbcTemplate.update(
            "UPDATE dish SET stock = ? WHERE id_dish = ?",
            EXISTING_STOCK, EXISTING_DISH_ID
        );
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD
        
        int decreaseAmount = 3;
        int expectedStock = EXISTING_STOCK - decreaseAmount;

        // 2. Ejercitar el método
        int newStock = dishDao.decreaseStock(EXISTING_DISH_ID, decreaseAmount);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Assert.assertEquals(expectedStock, newStock);
        Dish dish = em.find(Dish.class, EXISTING_DISH_ID);
        Assert.assertNotNull(dish);
        Assert.assertEquals(expectedStock, dish.getStock());
    }
    //    Unitario
    @Test
    @Rollback
    public void testDecreaseStockInsufficientStock() {
        // 1. Precondiciones - intentar decrementar más de lo disponible
        int decreaseAmount = EXISTING_STOCK + 5;

        // 2. Ejercitar el método
        int result = dishDao.decreaseStock(EXISTING_DISH_ID, decreaseAmount);

        // 3. Postcondiciones - debe retornar -1 indicando error
        Assert.assertEquals(-1, result);
    }
    //    Unitario
    @Test
    @Rollback
    public void testUpdateStock() {
        // 1. Precondiciones - verificar que el plato existe usando EntityManager directamente
        Dish dishBefore = em.find(Dish.class, EXISTING_DISH_ID);
        Assert.assertNotNull(dishBefore);
        
        int newStockValue = 50;

        // 2. Ejercitar el método
        dishDao.updateStock(newStockValue, EXISTING_DISH_ID);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Dish dish = em.find(Dish.class, EXISTING_DISH_ID);
        Assert.assertNotNull(dish);
        Assert.assertEquals(newStockValue, dish.getStock());
    }
    //    Unitario
    @Test
    @Rollback
    public void testDeleteDish() {
        // 1. Precondiciones - verificar que el plato existe usando EntityManager directamente
        Dish dishBefore = em.find(Dish.class, EXISTING_DISH_ID);
        Assert.assertNotNull(dishBefore);

        // 2. Ejercitar el método
        dishDao.deleteDish(EXISTING_DISH_ID);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - el plato debe estar marcado como eliminado (soft delete)
        // Verificamos usando SQL directo que deleted=true
        Boolean deleted = jdbcTemplate.queryForObject(
            "SELECT deleted FROM dish WHERE id_dish = ?",
            Boolean.class,
            EXISTING_DISH_ID
        );
        Assert.assertNotNull(deleted);
        Assert.assertTrue(deleted); // Verificar que deleted es true
    }
    //    Unitario
    @Test
    @Rollback
    public void testUpdateDish() {
        // 1. Precondiciones - verificar que el plato existe usando EntityManager directamente
        Dish dishBefore = em.find(Dish.class, EXISTING_DISH_ID);
        Assert.assertNotNull(dishBefore);
        
        String updatedName = "NombreActualizado";
        String updatedDescription = "DescripciónActualizada";
        double updatedPrice = 350.0;
        int updatedStock = 25;
        Category category = em.find(Category.class, EXISTING_CATEGORY_ID);

        // 2. Ejercitar el método
        dishDao.updateDish(EXISTING_DISH_ID, updatedName, category, updatedDescription, updatedStock, updatedPrice,
                Step.POSTRE, -1);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Dish dish = em.find(Dish.class, EXISTING_DISH_ID);
        Assert.assertNotNull(dish);
        Assert.assertEquals(updatedName, dish.getName());
        Assert.assertEquals(updatedDescription, dish.getDescription());
        Assert.assertEquals(updatedPrice, dish.getPrice(), 0.01);
        Assert.assertEquals(updatedStock, dish.getStock());
        Assert.assertEquals(Step.POSTRE, dish.getStep());
    }
}
