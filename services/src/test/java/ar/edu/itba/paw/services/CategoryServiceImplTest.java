package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.CategoryDao;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class CategoryServiceImplTest {

    @Mock
    private CategoryDao categoryDao;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private static final int CATEGORY_ID = 1;

    @Mock
    private Category category;
    @Mock
    private User user;
    @Mock
    private Chef chef;

    @Before
    public void setup() {
        Mockito.when(categoryDao.getCategory(CATEGORY_ID)).thenReturn(Optional.of(category));
        Mockito.when(categoryDao.getCategories()).thenReturn(Collections.singletonList(category));
    }

    @Test
    public void testGetCategory() {
        Optional<Category> result = categoryService.getCategory(CATEGORY_ID);
        assertTrue(result.isPresent());
        assertEquals(category, result.get());
    }

    @Test
    public void testGetCategories() {
        List<Category> result = categoryService.getCategories();
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(category, result.get(0));
    }

    @Test
    public void testGetCategoriesAndCantWithUser() {
        Mockito.when(categoryDao.getCategoriesAndCant(user)).thenReturn(Collections.singletonList(category));

        List<Category> result = categoryService.getCategoriesAndCant(user);

        assertNotNull(result);
        assertEquals(1, result.size());
        Mockito.verify(categoryDao).getCategoriesAndCant(user);
    }

    @Test
    public void testGetCategoriesAndCantWithoutUser() {
        Mockito.when(categoryDao.getCategoriesAndCant()).thenReturn(Collections.singletonList(category));

        List<Category> result = categoryService.getCategoriesAndCant(null);

        assertNotNull(result);
        assertEquals(1, result.size());
        Mockito.verify(categoryDao).getCategoriesAndCant();
    }
}
