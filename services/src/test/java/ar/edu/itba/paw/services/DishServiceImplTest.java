//package ar.edu.itba.paw.services;
//
//import ar.edu.itba.paw.interfaces.DishDao;
//import ar.edu.itba.paw.interfaces.ImageService;
//import ar.edu.itba.paw.models.Dish;
//import ar.edu.itba.paw.models.Image;
//import ar.edu.itba.paw.models.User;
//import org.junit.Assert;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.MockitoJUnitRunner;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Optional;
//
//import static org.mockito.Mockito.mock;
//
//@RunWith(MockitoJUnitRunner.class)
//public class DishServiceImplTest {
//
//    @InjectMocks
//    private DishServiceImpl dishService;
//    @Mock
//    private DishDao dishDao;
//
//    @Mock
//    private ImageServiceImpl imageService;
//
//    private static final int DISH_ID = 1;
//    private static final String NAME = "Name";
//    private static final String DESCRIPTION = "This is a description for testing.";
//    private static final int STOCK = 5;
//    private static final boolean STATUS = true;
//    private static final Double  PRICE = 400.5;
//    private static final int STEP = 1;
//    private static final int FK_CATEGORY = 1;
//    private static final int FK_IMAGE = 1;
//    private static final int FK_USER = 1;
//
//    private static final int DISH_ID2 = 2;
//    private static final String NAME2 = "Name2";
//    private static final String DESCRIPTION2 = "This is a description for testing.2.";
//    private static final int STOCK2 = 2;
//    private static final boolean STATUS2 = true;
//    private static final Double  PRICE2 = 2.2;
//    private static final int STEP2 = 2;
//    private static final int FK_CATEGORY2 = 2;
//    private static final int FK_IMAGE2 = 2;
//    private static final int FK_USER2 = 2;
//
//    private final static MultipartFile MOCK_IMAGE = mock(MultipartFile.class);
//
//
//
//    @Test
//    public void testCreate() throws IOException {
//        // 1. Precondiciones
//        Mockito.when(imageService.uploadImage(Mockito.eq(MOCK_IMAGE))).thenReturn(FK_IMAGE);
//
//        Mockito.when(dishDao.create(Mockito.eq(NAME), Mockito.eq(FK_CATEGORY), Mockito.eq(DESCRIPTION), Mockito.eq(STOCK), Mockito.eq(STATUS), Mockito.eq(PRICE), Mockito.eq(STEP), Mockito.eq(FK_IMAGE), Mockito.eq(FK_USER)))
//                .thenReturn(new Dish(DISH_ID, NAME, DESCRIPTION, STOCK, STATUS, PRICE, STEP, FK_CATEGORY, FK_IMAGE, FK_USER));
//
//
//        // 2. Ejercita la class under test
//            Dish maybeDish = dishService.create(NAME, FK_CATEGORY, DESCRIPTION, STOCK, STATUS, PRICE, STEP, MOCK_IMAGE,FK_USER);
//            Assert.assertNotNull(maybeDish);
//            Assert.assertEquals(DISH_ID, maybeDish.getId());
//            Assert.assertEquals(NAME, maybeDish.getName());
//            Assert.assertEquals(DESCRIPTION, maybeDish.getDescription());
//            Assert.assertEquals(STOCK, maybeDish.getStock());
//            Assert.assertEquals(STATUS, maybeDish.isStatus());
//            Assert.assertEquals(PRICE, maybeDish.getPrice());
//            Assert.assertEquals(STEP, maybeDish.getFkStep());
//            Assert.assertEquals(FK_CATEGORY, maybeDish.getFkCategory());
//            Assert.assertEquals(FK_IMAGE, maybeDish.getFkImage());
//            Assert.assertEquals(FK_USER, maybeDish.getFkUser());
//
//    }
//
//    @Test
//    public void getByIdNonExisting() {
//        // 1. Precondiciones
//        Mockito.when(dishDao.getDishById(Mockito.eq(DISH_ID))).thenReturn(Optional.empty());
//
//        // 2. Ejercita la class under test
//        Optional<Dish> maybeDish = dishService.getDishById(DISH_ID);
//
//        // 3. Postcondiciones
//        Assert.assertNotNull(maybeDish);
//        Assert.assertFalse(maybeDish.isPresent());
//    }
//
//    @Test
//    public void testFindByIdExistingDish() {
//        // 1. Precondiciones
//        Mockito.when(dishDao.getDishById(Mockito.eq(DISH_ID))).thenReturn(Optional.of(new Dish(DISH_ID, NAME, DESCRIPTION, STOCK, STATUS, PRICE, STEP, FK_CATEGORY, FK_IMAGE, FK_USER)));
//
//        // 2. Ejercita la class under test
//        Optional<Dish> maybeDish = dishService.getDishById(DISH_ID);
//
//        // 3. Postcondiciones - assertions
//        Assert.assertNotNull(maybeDish);
//        Assert.assertTrue(maybeDish.isPresent());
//        Assert.assertEquals(DISH_ID, maybeDish.get().getId());
//        Assert.assertEquals(NAME, maybeDish.get().getName());
//        Assert.assertEquals(DESCRIPTION, maybeDish.get().getDescription());
//        Assert.assertEquals(STOCK, maybeDish.get().getStock());
//        Assert.assertEquals(STATUS, maybeDish.get().isStatus());
//        Assert.assertEquals(PRICE, maybeDish.get().getPrice());
//    }
//
//    @Test
//    public void findAllDishes(){
//        // 1.Precondiciones
//        List<Dish> dishes = new ArrayList<>();
//        dishes.add(new Dish(DISH_ID, NAME, DESCRIPTION, STOCK, STATUS, PRICE, STEP, FK_CATEGORY, FK_IMAGE, FK_USER));
//        dishes.add(new Dish(DISH_ID2, NAME2, DESCRIPTION2, STOCK2, STATUS2, PRICE2, STEP2, FK_CATEGORY2, FK_IMAGE2, FK_USER2));
//
//        Mockito.when(dishDao.getDishes(1)).thenReturn(dishes);
//
//        // 2. Ejercita la class under test
//        List<Dish> maybeDishes = dishService.getDishes(null, null, 1, -1);
//
//        // 3. Postcondiciones
//        Assert.assertNotNull(maybeDishes);
//        Assert.assertEquals(2, maybeDishes.size());
//        Assert.assertEquals(DISH_ID, maybeDishes.get(0).getId());
//        Assert.assertEquals(NAME, maybeDishes.get(0).getName());
//        Assert.assertEquals(DESCRIPTION, maybeDishes.get(0).getDescription());
//        Assert.assertEquals(STOCK, maybeDishes.get(0).getStock());
//        Assert.assertEquals(STATUS, maybeDishes.get(0).isStatus());
//        Assert.assertEquals(PRICE, maybeDishes.get(0).getPrice());
//        Assert.assertEquals(FK_CATEGORY, maybeDishes.get(0).getFkCategory());
//        Assert.assertEquals(FK_IMAGE, maybeDishes.get(0).getFkImage());
//        Assert.assertEquals(FK_USER, maybeDishes.get(0).getFkUser());
//        Assert.assertEquals(DISH_ID2, maybeDishes.get(1).getId());
//        Assert.assertEquals(NAME2, maybeDishes.get(1).getName());
//        Assert.assertEquals(DESCRIPTION2, maybeDishes.get(1).getDescription());
//        Assert.assertEquals(STOCK2, maybeDishes.get(1).getStock());
//        Assert.assertEquals(STATUS2, maybeDishes.get(1).isStatus());
//        Assert.assertEquals(PRICE2, maybeDishes.get(1).getPrice());
//        Assert.assertEquals(FK_CATEGORY2, maybeDishes.get(1).getFkCategory());
//        Assert.assertEquals(FK_IMAGE2, maybeDishes.get(1).getFkImage());
//        Assert.assertEquals(FK_USER2, maybeDishes.get(1).getFkUser());
//    }
//
//    @Test
//    public void findByName(){
//        List<Dish> dishes = new ArrayList<>();
//        dishes.add(new Dish(DISH_ID, NAME, DESCRIPTION, STOCK, STATUS, PRICE, STEP, FK_CATEGORY, FK_IMAGE, FK_USER));
//
//        Mockito.when(dishDao.searchDishesByName(Mockito.eq(NAME))).thenReturn(dishes);
//
//        List<Dish> maybeDishes = dishService.searchDishesByName(NAME);
//
//        Assert.assertNotNull(maybeDishes);
//        Assert.assertEquals(1, maybeDishes.size());
//        Assert.assertEquals(DISH_ID, maybeDishes.get(0).getId());
//        Assert.assertEquals(NAME, maybeDishes.get(0).getName());
//        Assert.assertEquals(DESCRIPTION, maybeDishes.get(0).getDescription());
//        Assert.assertEquals(STOCK, maybeDishes.get(0).getStock());
//        Assert.assertEquals(STATUS, maybeDishes.get(0).isStatus());
//        Assert.assertEquals(PRICE, maybeDishes.get(0).getPrice());
//        Assert.assertEquals(FK_CATEGORY, maybeDishes.get(0).getFkCategory());
//        Assert.assertEquals(FK_IMAGE, maybeDishes.get(0).getFkImage());
//        Assert.assertEquals(FK_USER, maybeDishes.get(0).getFkUser());
//    }
//
//}
