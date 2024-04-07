package ar.edu.itba.paw.interfaces;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;

public interface ImageService {
    int uploadImage (byte[] image);

    byte[] getImage (int fkImage);
}
