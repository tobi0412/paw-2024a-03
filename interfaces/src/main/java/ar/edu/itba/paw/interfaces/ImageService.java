package ar.edu.itba.paw.interfaces;

import java.io.File;

public interface ImageService {
    int uploadImage (File image);

    File getImage (int fkImage);
}
