/*package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.DishDao;
import ar.edu.itba.paw.models.Dish;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class DishServiceImplTest {

    @InjectMocks
    private DishServiceImpl dishService;
    @Mock
    private DishDao dishDao;

    private static final int DISH_ID = 1;
    private static final String NAME = "Name";
    private static final int CATEGORY = 1; //todo preguntar cómo testear esto porque la category la damos de un dropdown de categorias existentes
    private static final String DESCRIPTION = "This is a description for testing.";
    private static final int STOCK = 5;
    private static final boolean STATUS = true;
    private static final Double  PRICE = 400.5;
    private static final int STEP = 1;
    private static final String MAIL = "mail@mail.com";
    private static final String PHONE = "44447777";
    private static final int NEIGHBORHOOD = 8;
    private static final int IMAGE  = 1;
    private static final int DNI = 40111222;

    private static final int USER_ID = 1;
    private static final String USERNAME = "Username";


//    @Test
//    public void getByIdNonExisting() {
//        // 1. Precondiciones
//        Mockito.when(dishDao.getDishById((int) Mockito.anyLong())).thenReturn(Optional.empty());
//
//        // 2. Ejercita la class under test
//        Optional<Dish> maybeDish = dishService.getDishById(DISH_ID);
//
//        // 3. Postcondiciones
//        Assert.assertNotNull(maybeDish);
//        Assert.assertFalse(maybeDish.isPresent());
//    }

//    @Test
//    public void testFindByIdExistingUser() {
//        // 1. Precondiciones
//        Mockito.when(dishDao.getDishById(Mockito.eq(DISH_ID))).thenReturn(Optional.of(new Dish(DISH_ID, NAME, DESCRIPTION, STOCK, STATUS, PRICE, PHONE, MAIL, STEP, CATEGORY, IMAGE, NEIGHBORHOOD, DNI)));
//        // 2. Ejercita la class under test
//        Optional<Dish> maybeDish = dishService.getDishById(DISH_ID);
//
//        // 3. Postcondiciones - assertions
//        Assert.assertNotNull(maybeDish);
//        Assert.assertFalse(maybeDish.isPresent());
//        Assert.assertEquals(DISH_ID, maybeDish.get().getId());
//    }
}
*/