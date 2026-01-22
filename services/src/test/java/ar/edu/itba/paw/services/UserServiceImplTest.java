package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.exceptions.EmailAlreadyTakenException;
import ar.edu.itba.paw.models.User;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private static final int USER_ID = 1;
    private static final String NAME = "name";
    private static final String SURNAME = "surname";
    private static final String MAIL = "username@mail.com";
    private static final String PASSWORD = "password";
    private static final String ENCODED_PASSWORD = "encoded_password";
    private static final int PHONE = 12345678;
    private static final boolean IS_CHEF = false;

    @Before
    public void setUp() throws Exception {
        java.lang.reflect.Field field = UserServiceImpl.class.getDeclaredField("passwordEncoder");
        field.setAccessible(true);
        field.set(userService, passwordEncoder);
    }

    @Test
    public void testCreate() {
        // 1. Precondiciones
        Mockito.when(passwordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
        Mockito.when(userDao.mailAvailable(Mockito.eq(MAIL))).thenReturn(true);
        Mockito.when(userDao.register(Mockito.eq(NAME), Mockito.eq(SURNAME), Mockito.eq(MAIL),
                Mockito.eq(ENCODED_PASSWORD), Mockito.eq(String.valueOf(PHONE))))
                .thenReturn(new User(NAME, SURNAME, MAIL, String.valueOf(PHONE), ENCODED_PASSWORD, IS_CHEF));

        // 2. Ejercita la class under test
        User maybeUser = userService.register(NAME, SURNAME, MAIL, PASSWORD, String.valueOf(PHONE));

        // 3. Postcondiciones - assertions
        Assert.assertNotNull(maybeUser);
        Assert.assertEquals(NAME, maybeUser.getFirstName());
        Assert.assertEquals(SURNAME, maybeUser.getLastName());
        Assert.assertEquals(MAIL, maybeUser.getEmail());
        Assert.assertEquals(ENCODED_PASSWORD, maybeUser.getPassword());
        Assert.assertEquals(String.valueOf(PHONE), maybeUser.getPhoneNumber());

    }

    @Test
    public void testFindByIdNonExisting() {
        // 1. Precondiciones
        Mockito.when(userDao.findById(Mockito.eq(USER_ID))).thenReturn(Optional.empty());

        // 2. Ejercita la class under test
        Optional<User> maybeUser = userService.findById(USER_ID);

        // 3. Postcondiciones - assertions
        Assert.assertNotNull(maybeUser);
        Assert.assertFalse(maybeUser.isPresent());
    }

    @Test
    public void testFindByIdExistingUser() {
        // 1. Precondiciones
        Mockito.when(userDao.findById(Mockito.eq(USER_ID)))
                .thenReturn(Optional.of(new User(NAME, SURNAME, MAIL, String.valueOf(PHONE), PASSWORD, IS_CHEF)));

        // 2. Ejercita la class under test
        Optional<User> maybeUser = userService.findById(USER_ID);

        // 3. Postcondiciones - assertions
        Assert.assertNotNull(maybeUser);
        Assert.assertTrue(maybeUser.isPresent());
        Assert.assertEquals(NAME, maybeUser.get().getFirstName());
        Assert.assertEquals(SURNAME, maybeUser.get().getLastName());
        Assert.assertEquals(MAIL, maybeUser.get().getEmail());
        Assert.assertEquals(PASSWORD, maybeUser.get().getPassword());
        Assert.assertEquals(String.valueOf(PHONE), maybeUser.get().getPhoneNumber());
    }

    @Test
    public void testFindByMail() {
        // 1. Precondiciones
        Mockito.when(userDao.findByMail(Mockito.eq(MAIL)))
                .thenReturn(Optional.of(new User(NAME, SURNAME, MAIL, String.valueOf(PHONE), PASSWORD, IS_CHEF)));

        // 2. Ejercita la class under test
        Optional<User> maybeUser = userService.findByMail(MAIL);

        // 3. Postcondiciones - assertions
        Assert.assertNotNull(maybeUser);
        Assert.assertTrue(maybeUser.isPresent());
        Assert.assertEquals(NAME, maybeUser.get().getFirstName());
        Assert.assertEquals(SURNAME, maybeUser.get().getLastName());
        Assert.assertEquals(MAIL, maybeUser.get().getEmail());
        Assert.assertEquals(PASSWORD, maybeUser.get().getPassword());
        Assert.assertEquals(String.valueOf(PHONE), maybeUser.get().getPhoneNumber());
    }

    @Test
    public void testFindByMailNonExisting() {
        // 1. Precondiciones
        Mockito.when(userDao.findByMail(Mockito.eq(MAIL))).thenReturn(Optional.empty());

        // 2. Ejercita la class under test
        Optional<User> maybeUser = userService.findByMail(MAIL);

        // 3. Postcondiciones - assertions
        Assert.assertNotNull(maybeUser);
        Assert.assertFalse(maybeUser.isPresent());
    }

    @Test(expected = EmailAlreadyTakenException.class)
    public void testRegisterWithExistingEmail() {
        // 1. Precondiciones - email ya está en uso
        Mockito.when(userDao.mailAvailable(Mockito.eq(MAIL))).thenReturn(false);

        // 2. Ejercita la class under test - debería lanzar EmailAlreadyTakenException
        userService.register(NAME, SURNAME, MAIL, PASSWORD, String.valueOf(PHONE));
    }

}
