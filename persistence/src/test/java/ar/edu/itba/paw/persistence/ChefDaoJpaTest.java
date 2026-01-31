package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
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
public class ChefDaoJpaTest {

    private static final int ID_USER = 4;
    private static final int FK_NEIGHBORHOOD = 5;
    private static final String ADDRESS = "ADDRESS";
    private static final int FK_IMAGE = 1;
    private static final String DESCRIPTION = "DESCRIPTION";
    private static final int ID_USER2 = 2;
    private static final String CBU = "1234567890123456789012";

    // Constantes para tests de escritura
    private static final String NEW_ADDRESS = "Nueva Direccion 123";
    private static final String NEW_DESCRIPTION = "Nueva descripcion del chef";
    private static final String NEW_CBU = "9876543210987654321098";
    private static final String CHEFS_TABLE = "chef";

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private ChefDaoJPA chefDao;

    @Autowired
    private UserDaoJPA userDao;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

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

    // ==================== TESTS DE ESCRITURA ====================

    //    Unitario
    @Rollback
    @Test
    public void testRegisterChef() {
        // 1. Precondiciones
        int rows = JdbcTestUtils.countRowsInTable(jdbcTemplate, CHEFS_TABLE);
        User user = em.find(User.class, ID_USER2);
        Neighborhood neighborhood = em.find(Neighborhood.class, FK_NEIGHBORHOOD);

        // 2. Ejercitar el método
        Chef chef = chefDao.registerChef(user, neighborhood, NEW_ADDRESS, FK_IMAGE, NEW_DESCRIPTION, true, true,
                NEW_CBU);
        em.flush();

        // 3. Postcondiciones
        Assert.assertNotNull(chef);
        Assert.assertEquals(NEW_ADDRESS, chef.getAddress());
        Assert.assertEquals(NEW_DESCRIPTION, chef.getDescription());
        Assert.assertTrue(chef.isCash());
        Assert.assertTrue(chef.isTransfer());
        Assert.assertEquals(NEW_CBU, chef.getCbu());
        Assert.assertEquals(rows + 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, CHEFS_TABLE));

        // Verificar que el chef fue persistido correctamente en la base de datos usando EntityManager directamente
        em.clear(); // Clear cache to force fresh read from database
        Chef persistedChef = em.find(Chef.class, ID_USER2);
        Assert.assertNotNull(persistedChef);
        Assert.assertEquals(NEW_ADDRESS, persistedChef.getAddress());
        Assert.assertEquals(NEW_DESCRIPTION, persistedChef.getDescription());
    }
    //    Unitario
    @Rollback
    @Test
    public void testEditChef() {
        // 1. Precondiciones - verificar que el chef existe usando EntityManager directamente
        Chef chefBefore = em.find(Chef.class, ID_USER);
        Assert.assertNotNull(chefBefore);
        
        String updatedFirstName = "NuevoNombre";
        String updatedLastName = "NuevoApellido";
        String updatedPhone = "99999999";
        String updatedAddress = "Direccion Actualizada 456";
        String updatedDescription = "Descripcion actualizada";
        Neighborhood neighborhood = em.find(Neighborhood.class, FK_NEIGHBORHOOD);

        // 2. Ejercitar el método
        Chef editedChef = chefDao.editChef(ID_USER, updatedFirstName, updatedLastName, updatedPhone, updatedAddress,
                updatedDescription, neighborhood, -1, false, true, NEW_CBU);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Assert.assertNotNull(editedChef);
        Assert.assertEquals(updatedFirstName, editedChef.getFirstName());
        Assert.assertEquals(updatedLastName, editedChef.getLastName());
        Assert.assertEquals(updatedPhone, editedChef.getPhoneNumber());
        Assert.assertEquals(updatedAddress, editedChef.getAddress());
        Assert.assertEquals(updatedDescription, editedChef.getDescription());
        Assert.assertFalse(editedChef.isCash());
        Assert.assertTrue(editedChef.isTransfer());

        // Verificar persistencia usando EntityManager directamente
        Chef foundChef = em.find(Chef.class, ID_USER);
        Assert.assertNotNull(foundChef);
        Assert.assertEquals(updatedFirstName, foundChef.getFirstName());
    }
    //    Unitario
    @Rollback
    @Test
    public void testRateChef() {
        // 1. Precondiciones - obtener valores iniciales usando EntityManager directamente
        Chef chefBefore = em.find(Chef.class, ID_USER);
        Assert.assertNotNull(chefBefore);
        double initialRating = chefBefore.getRating();
        int initialRatingQty = chefBefore.getRatingQty();

        // 2. Ejercitar el método
        chefDao.rateChef(chefBefore, 5);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Chef chefAfter = em.find(Chef.class, ID_USER);
        Assert.assertNotNull(chefAfter);
        Assert.assertEquals(initialRatingQty + 1, chefAfter.getRatingQty());
        // El rating debe haber cambiado
        Assert.assertTrue(chefAfter.getRating() > initialRating || initialRating == 0);
    }

}
