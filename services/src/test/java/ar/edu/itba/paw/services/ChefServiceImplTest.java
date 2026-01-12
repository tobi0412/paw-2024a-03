package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ChefDao;
import ar.edu.itba.paw.interfaces.DishService;
import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.interfaces.PaginationService;
import ar.edu.itba.paw.interfaces.ReviewService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.ValidationService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;

@RunWith(MockitoJUnitRunner.class)
public class ChefServiceImplTest {

    @Mock
    private ChefDao chefDao;
    @Mock
    private ImageService imageService;
    @Mock
    private NeighborhoodService neighborhoodService;
    @Mock
    private ReviewService reviewService;
    @Mock
    private UserService userService;
    @Mock
    private ValidationService validationService;
    @Mock
    private DishService dishService;
    @Mock
    private PaginationService paginationService;

    @InjectMocks
    private ChefServiceImpl chefService;

    private static final int CHEF_ID = 1;
    private static final String ADDRESS = "Address 123";
    private static final String DESCRIPTION = "Best chef";
    private static final boolean CASH = true;
    private static final boolean TRANSFER = false;
    private static final String CBU = "123456789";

    @Mock
    private User user;
    @Mock
    private Neighborhood neighborhood;
    @Mock
    private MultipartFile image;
    @Mock
    private Chef chef;

    @Before
    public void setup() {
        Mockito.when(chefDao.findChefById(CHEF_ID)).thenReturn(Optional.of(chef));
    }

    @Test
    public void testFindChefById() {
        Optional<Chef> result = chefService.findChefById(CHEF_ID);
        assertTrue(result.isPresent());
        assertEquals(chef, result.get());
    }

    @Test
    public void testRegisterChef() throws IOException {
        Mockito.when(imageService.uploadImage(any(MultipartFile.class))).thenReturn(1);
        Mockito.when(chefDao.registerChef(any(), any(), anyString(), anyInt(), anyString(), anyBoolean(), anyBoolean(),
                anyString()))
                .thenReturn(chef);

        Chef result = chefService.registerChef(user, neighborhood, ADDRESS, image, DESCRIPTION, CASH, TRANSFER, CBU);

        assertNotNull(result);
        assertEquals(chef, result);
        Mockito.verify(imageService).uploadImage(image);
        Mockito.verify(chefDao).registerChef(user, neighborhood, ADDRESS, 1, DESCRIPTION, CASH, TRANSFER, CBU);
    }

    @Test
    public void testRegisterChefNoImage() throws IOException {
        Mockito.when(chefDao.registerChef(any(), any(), anyString(), anyInt(), anyString(), anyBoolean(), anyBoolean(),
                anyString()))
                .thenReturn(chef);

        Chef result = chefService.registerChef(user, neighborhood, ADDRESS, null, DESCRIPTION, CASH, TRANSFER, CBU);

        assertNotNull(result);
        assertEquals(chef, result);
        Mockito.verify(imageService, Mockito.never()).uploadImage(any(MultipartFile.class));
        Mockito.verify(chefDao).registerChef(user, neighborhood, ADDRESS, -1, DESCRIPTION, CASH, TRANSFER, CBU);
    }
//
    @Test
    public void testRegisterChefComplete() throws IOException {
        Mockito.when(imageService.uploadImage(any(MultipartFile.class))).thenReturn(1);
        Mockito.when(chefDao.registerChef(any(), any(), anyString(), anyInt(), anyString(), anyBoolean(), anyBoolean(),
                anyString()))
                .thenReturn(chef);
        Mockito.when(user.getId()).thenReturn(1);

        Chef result = chefService.registerChefComplete(user, neighborhood, ADDRESS, image, DESCRIPTION, CASH, TRANSFER,
                CBU);

        assertNotNull(result);
        assertEquals(chef, result);
        Mockito.verify(userService).setIsChef(1);
    }
}
