package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.NeighborhoodDao;
import ar.edu.itba.paw.models.Neighborhood;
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
public class NeighborhoodServiceImplTest {

    @Mock
    private NeighborhoodDao neighborhoodDao;

    @InjectMocks
    private NeighborhoodServiceImpl neighborhoodService;

    private static final int NEIGHBORHOOD_ID = 1;

    @Mock
    private Neighborhood neighborhood;
    @Mock
    private User user;

    @Before
    public void setup() {
        Mockito.when(neighborhoodDao.getNeighborhood(NEIGHBORHOOD_ID)).thenReturn(Optional.of(neighborhood));
        Mockito.when(neighborhoodDao.getNeighborhoods()).thenReturn(Collections.singletonList(neighborhood));
    }

    @Test
    public void testGetNeighborhood() {
        Optional<Neighborhood> result = neighborhoodService.getNeighborhood(NEIGHBORHOOD_ID);
        assertTrue(result.isPresent());
        assertEquals(neighborhood, result.get());
    }

    @Test
    public void testGetNeighborhoods() {
        List<Neighborhood> result = neighborhoodService.getNeighborhoods();
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(neighborhood, result.get(0));
    }

    @Test
    public void testGetNeighborhoodsAndCantWithUser() {
        Mockito.when(neighborhoodDao.getNeighborhoodsAndCant(user)).thenReturn(Collections.singletonList(neighborhood));

        List<Neighborhood> result = neighborhoodService.getNeighborhoodsAndCant(user);

        assertNotNull(result);
        assertEquals(1, result.size());
        Mockito.verify(neighborhoodDao).getNeighborhoodsAndCant(user);
    }

    @Test
    public void testGetNeighborhoodsAndCantWithoutUser() {
        Mockito.when(neighborhoodDao.getNeighborhoodsAndCant()).thenReturn(Collections.singletonList(neighborhood));

        List<Neighborhood> result = neighborhoodService.getNeighborhoodsAndCant(null);

        assertNotNull(result);
        assertEquals(1, result.size());
        Mockito.verify(neighborhoodDao).getNeighborhoodsAndCant();
    }
}
