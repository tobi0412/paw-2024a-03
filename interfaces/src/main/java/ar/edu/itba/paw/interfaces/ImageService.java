package ar.edu.itba.paw.interfaces;


import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ImageService {
    int uploadImage(MultipartFile file) throws IOException;

    int uploadImage(byte[] imageBytes) throws IOException;

    byte[] getImage (int fkImage);
}
