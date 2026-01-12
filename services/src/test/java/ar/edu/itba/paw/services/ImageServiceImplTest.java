package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ImageDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class ImageServiceImplTest {

    @Mock
    private ImageDao imageDao;

    @InjectMocks
    private ImageServiceImpl imageService;

    @Mock
    private MultipartFile file;

    @Test
    public void testUploadImage() throws IOException {
        byte[] bytes = new byte[] { 1, 2, 3 };
        Mockito.when(file.isEmpty()).thenReturn(false);
        Mockito.when(file.getBytes()).thenReturn(bytes);
        Mockito.when(imageDao.uploadImage(bytes)).thenReturn(1);

        int result = imageService.uploadImage(file);

        assertEquals(1, result);
        Mockito.verify(imageDao).uploadImage(bytes);
    }

    @Test
    public void testUploadImageEmpty() throws IOException {
        Mockito.when(file.isEmpty()).thenReturn(true);

        int result = imageService.uploadImage(file);

        assertEquals(-1, result);
        Mockito.verify(imageDao, Mockito.never()).uploadImage(any());
    }
    @Test
    public void testUploadImageNull() throws IOException {
        int result = imageService.uploadImage((MultipartFile) null);

        assertEquals(-1, result);
        Mockito.verify(imageDao, Mockito.never()).uploadImage(any());
    }

    @Test
    public void testGetImage() {
        byte[] bytes = new byte[] { 1, 2, 3 };
        Mockito.when(imageDao.getImage(1)).thenReturn(bytes);

        byte[] result = imageService.getImage(1);

        assertEquals(bytes, result);
    }
}
