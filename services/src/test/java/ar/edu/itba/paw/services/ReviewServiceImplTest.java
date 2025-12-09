package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ReviewDao;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

@RunWith(MockitoJUnitRunner.class)
public class ReviewServiceImplTest {

    @Mock
    private ReviewDao reviewDao;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    @Mock
    private Chef chef;
    @Mock
    private User user;
    @Mock
    private Review review;

    private static final int RATING = 5;
    private static final String COMMENT = "Great food";
    private static final LocalDateTime DATE = LocalDateTime.now();

    @Test
    public void testCreate() {
        Mockito.when(reviewDao.create(anyInt(), any(), any(), any(), any())).thenReturn(review);

        Review result = reviewService.create(RATING, COMMENT, chef, user, DATE);

        assertNotNull(result);
        assertEquals(review, result);
        Mockito.verify(reviewDao).create(RATING, COMMENT, chef, user, DATE);
    }

    @Test
    public void testGetReviewsByChef() {
        Mockito.when(reviewDao.getReviewsByChef(any(), anyInt())).thenReturn(Collections.singletonList(review));

        List<Review> result = reviewService.getReviewsByChef(chef, 1);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(review, result.get(0));
    }

    @Test
    public void testGetReviewsByUser() {
        Mockito.when(reviewDao.getReviewsByUser(any())).thenReturn(Collections.singletonList(review));

        List<Review> result = reviewService.getReviewsByUser(user);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(review, result.get(0));
    }
}
