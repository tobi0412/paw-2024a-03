package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CategoryService;
import ar.edu.itba.paw.interfaces.DishDao;
import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Step;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class DishServiceImplTest {

    @InjectMocks
    private DishServiceImpl dishService;
    @Mock
    private DishDao dishDao;

    @Mock
    private ImageService imageService;

    @Mock
    private NeighborhoodService neighborhoodService;

    @Mock
    private CategoryService categoryService;

    private static final int DISH_ID = 1;
    private static final String NAME = "Name";
    private static final String DESCRIPTION = "This is a description for testing.";
    private static final int STOCK = 5;
    private static final boolean STATUS = true;
    private static final Double PRICE = 400.5;
    private static final int STEP_NUM = 1;
    private static final int FK_CATEGORY = 1;
    private static final int FK_IMAGE = 1;
    private static final int FK_USER = 1;

    private static final int DISH_ID2 = 2;
    private static final String NAME2 = "Name2";
    private static final String DESCRIPTION2 = "This is a description for testing.2.";
    private static final int STOCK2 = 2;
    private static final boolean STATUS2 = true;
    private static final Double PRICE2 = 2.2;
    private static final int STEP_NUM2 = 2;
    private static final int FK_CATEGORY_2 = 2;
    private static final int FK_IMAGE2 = 2;
    private static final int FK_USER2 = 2;

    private final static MultipartFile MOCK_IMAGE = mock(MultipartFile.class);

    @Mock
    private Category category;

    // Step is an enum, cannot be mocked
    private final Step step = Step.ENTRADA;

    @Mock
    private Chef chef;

    @Test
    public void testCreate() throws IOException {
        // 1. Precondiciones
        Mockito.when(imageService.uploadImage(Mockito.eq(MOCK_IMAGE))).thenReturn(FK_IMAGE);

        Mockito.when(dishDao.create(Mockito.eq(NAME), Mockito.any(Category.class), Mockito.eq(DESCRIPTION),
                Mockito.eq(STOCK), Mockito.eq(STATUS), Mockito.eq(PRICE), Mockito.any(Step.class), Mockito.eq(FK_IMAGE),
                Mockito.any(Chef.class)))
                .thenReturn(new Dish(NAME, DESCRIPTION, STOCK, STATUS, PRICE, step, category, FK_IMAGE, chef, false));

        // 2. Ejercita la class under test
        Dish maybeDish = dishService.create(NAME, category, DESCRIPTION, STOCK, STATUS, PRICE, step, MOCK_IMAGE, chef);
        Assert.assertNotNull(maybeDish);
        Assert.assertEquals(NAME, maybeDish.getName());
        Assert.assertEquals(DESCRIPTION, maybeDish.getDescription());
        Assert.assertEquals(STOCK, maybeDish.getStock());
        Assert.assertEquals(STATUS, maybeDish.isStatus());
        Assert.assertEquals(PRICE, maybeDish.getPrice());
        Assert.assertEquals(step, maybeDish.getStep());
        Assert.assertEquals(category, maybeDish.getCategory());
        Assert.assertEquals(FK_IMAGE, maybeDish.getFkImage());
        Assert.assertEquals(chef, maybeDish.getChef());

    }

    @Test
    public void getByIdNonExisting() {
        // 1. Precondiciones
        Mockito.when(dishDao.getDishById(Mockito.eq(DISH_ID))).thenReturn(Optional.empty());

        // 2. Ejercita la class under test
        Optional<Dish> maybeDish = dishService.getDishById(DISH_ID);

        // 3. Postcondiciones
        Assert.assertNotNull(maybeDish);
        Assert.assertFalse(maybeDish.isPresent());
    }

    @Test
    public void testFindByIdExistingDish() {
        // 1. Precondiciones
        Mockito.when(dishDao.getDishById(Mockito.eq(DISH_ID))).thenReturn(Optional.of(
                new Dish(NAME, DESCRIPTION, STOCK, STATUS, PRICE, step, category, FK_IMAGE, chef, false)));

        // 2. Ejercita la class under test
        Optional<Dish> maybeDish = dishService.getDishById(DISH_ID);

        // 3. Postcondiciones - assertions
        Assert.assertNotNull(maybeDish);
        Assert.assertTrue(maybeDish.isPresent());
        Assert.assertEquals(NAME, maybeDish.get().getName());
        Assert.assertEquals(DESCRIPTION, maybeDish.get().getDescription());
        Assert.assertEquals(STOCK, maybeDish.get().getStock());
        Assert.assertEquals(STATUS, maybeDish.get().isStatus());
        Assert.assertEquals(PRICE, maybeDish.get().getPrice());
    }

    @Test
    public void findAllDishes() {
        // 1.Precondiciones
        List<Dish> dishes = new ArrayList<>();
        dishes.add(
                new Dish(NAME, DESCRIPTION, STOCK, STATUS, PRICE, step, category, FK_IMAGE, chef, false));
        dishes.add(new Dish(NAME2, DESCRIPTION2, STOCK2, STATUS2, PRICE2, step, category, FK_IMAGE2,
                chef, false));

        Mockito.when(dishDao.queryBuilder(any(), any(), any(), anyInt(), anyInt(), anyInt(), anyInt(), anyInt(), any()))
                .thenReturn(dishes);

        // 2. Ejercita la class under test
        List<Dish> maybeDishes = dishService.getDishes(null, null, 1, null, 0, 1000, 1);

        // 3. Postcondiciones
        Assert.assertNotNull(maybeDishes);
        Assert.assertEquals(2, maybeDishes.size());
        Assert.assertEquals(NAME, maybeDishes.get(0).getName());
    }

    @Test
    public void findByName() {
        List<Dish> dishes = new ArrayList<>();
        dishes.add(
                new Dish(NAME, DESCRIPTION, STOCK, STATUS, PRICE, step, category, FK_IMAGE, chef, false));

        Mockito.when(dishDao.searchDishesByName(anyString())).thenReturn(dishes);

        List<Dish> maybeDishes = dishService.searchDishesByName(NAME);

        Assert.assertNotNull(maybeDishes);
        Assert.assertEquals(1, maybeDishes.size());
        Assert.assertEquals(NAME, maybeDishes.get(0).getName());
    }

}
