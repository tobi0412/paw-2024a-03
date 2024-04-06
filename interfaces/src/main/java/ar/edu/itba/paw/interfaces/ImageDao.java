package ar.edu.itba.paw.interfaces;

import java.io.File;

public interface ImageDao {
    int uploadImage (File image);

    File getImage (int fkImage);
}
