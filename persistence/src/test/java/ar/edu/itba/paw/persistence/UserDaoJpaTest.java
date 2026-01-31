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
    public void setup() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    //    Unitario
    @Rollback
    @Test
    public void testGetById() {
        final Optional<User> user = userDao.findById(EXISTING_ID);

        Assert.assertTrue(user.isPresent());
        Assert.assertEquals(EXISTING_ID, user.get().getId());
    }

    //    Unitario
    @Rollback
    @Test
    public void testGetByEmail() {
        final Optional<User> user = userDao.findByMail(EXISTING_EMAIL);

        Assert.assertTrue(user.isPresent());
        Assert.assertEquals(EXISTING_EMAIL, user.get().getEmail());
    }

    //    Unitario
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

    // ==================== TESTS DE ESCRITURA ====================

    //    Unitario
    @Rollback
    @Test
    public void testRegister() {
        // 1. Precondiciones
        int rows = JdbcTestUtils.countRowsInTable(jdbcTemplate, USERS_TABLE);

        // 2. Ejercitar el método
        User user = userDao.register(NAME, LAST_NAME, EMAIL, PASSWORD, PHONE);
        em.flush();

        // 3. Postcondiciones
        Assert.assertNotNull(user);
        Assert.assertTrue(user.getId() > 0);
        Assert.assertEquals(NAME, user.getFirstName());
        Assert.assertEquals(LAST_NAME, user.getLastName());
        Assert.assertEquals(EMAIL, user.getEmail());
        Assert.assertEquals(PHONE, user.getPhoneNumber());
        Assert.assertFalse(user.isIsChef());
        Assert.assertEquals(rows + 1, JdbcTestUtils.countRowsInTable(jdbcTemplate, USERS_TABLE));
    }

    //    Unitario
    @Rollback
    @Test
    public void testEditUser() {
        // 1. Precondiciones - verificar que el usuario existe usando EntityManager directamente
        User userBefore = em.find(User.class, EXISTING_ID);
        Assert.assertNotNull(userBefore);
        
        String updatedFirstName = "NuevoNombre";
        String updatedLastName = "NuevoApellido";
        String updatedPhone = "99999999";

        // 2. Ejercitar el método
        User editedUser = userDao.editUser(EXISTING_ID, updatedFirstName, updatedLastName, updatedPhone);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        Assert.assertNotNull(editedUser);
        Assert.assertEquals(updatedFirstName, editedUser.getFirstName());
        Assert.assertEquals(updatedLastName, editedUser.getLastName());
        Assert.assertEquals(updatedPhone, editedUser.getPhoneNumber());

        // Verificar persistencia usando EntityManager directamente
        User foundUser = em.find(User.class, EXISTING_ID);
        Assert.assertNotNull(foundUser);
        Assert.assertEquals(updatedFirstName, foundUser.getFirstName());
    }

    //    Unitario
    @Rollback
    @Test
    public void testEditUserPartialUpdate() {
        // 1. Precondiciones - solo actualizar el nombre
        String updatedFirstName = "SoloNombre";

        // 2. Ejercitar el método
        User editedUser = userDao.editUser(EXISTING_ID, updatedFirstName, null, null);
        em.flush();

        // 3. Postcondiciones
        Assert.assertNotNull(editedUser);
        Assert.assertEquals(updatedFirstName, editedUser.getFirstName());
        // Los otros campos deben mantener sus valores originales
        Assert.assertEquals(EXISTING_LAST_NAME, editedUser.getLastName());
        Assert.assertEquals(EXISTING_PHONE, editedUser.getPhoneNumber());
    }

    //    Unitario
    @Rollback
    @Test
    public void testChangePassword() {
        // 1. Precondiciones - verificar que el usuario existe usando EntityManager directamente
        User userBefore = em.find(User.class, EXISTING_ID);
        Assert.assertNotNull(userBefore);
        
        String newPassword = "newPassword123";

        // 2. Ejercitar el método
        userDao.changePassword(EXISTING_EMAIL, newPassword);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        User userAfter = em.find(User.class, EXISTING_ID);
        Assert.assertNotNull(userAfter);
        Assert.assertEquals(newPassword, userAfter.getPassword());
    }

    //    Unitario
    @Rollback
    @Test
    public void testSetIsChef() {
        // 1. Precondiciones - establecer is_chef=false usando SQL directo y verificar con EntityManager
        jdbcTemplate.update(
            "UPDATE users SET is_chef = ? WHERE id_user = ?",
            false, EXISTING_ID
        );
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD
        
        User userBefore = em.find(User.class, EXISTING_ID);
        Assert.assertNotNull(userBefore);
        Assert.assertFalse(userBefore.isIsChef());

        // 2. Ejercitar el método
        userDao.setIsChef(EXISTING_ID);
        em.flush();
        em.clear(); // Limpiar cache para forzar lectura fresca desde la BD

        // 3. Postcondiciones - verificar usando EntityManager directamente
        User userAfter = em.find(User.class, EXISTING_ID);
        Assert.assertNotNull(userAfter);
        Assert.assertTrue(userAfter.isIsChef());
    }

    //    Unitario
    @Rollback
    @Test
    public void testMailAvailable() {
        // 1. Precondiciones - email existente
        boolean existingEmailAvailable = userDao.mailAvailable(EXISTING_EMAIL);

        // 2. Postcondiciones
        Assert.assertFalse(existingEmailAvailable); // El email ya existe, no está disponible
    }

    //    Unitario
    @Rollback
    @Test
    public void testMailAvailableForNewEmail() {
        // 1. Precondiciones - email nuevo
        String newEmail = "nuevoemail@test.com";

        // 2. Ejercitar el método
        boolean newEmailAvailable = userDao.mailAvailable(newEmail);

        // 3. Postcondiciones
        Assert.assertTrue(newEmailAvailable); // El email no existe, está disponible
    }

    //    Unitario
    @Rollback
    @Test
    public void testGetUserName() {
        // 1. Precondiciones

        // 2. Ejercitar el método
        String userName = userDao.getUserName(EXISTING_ID);

        // 3. Postcondiciones
        Assert.assertNotNull(userName);
        Assert.assertEquals(EXISTING_NAME + " " + EXISTING_LAST_NAME, userName);
    }

}
