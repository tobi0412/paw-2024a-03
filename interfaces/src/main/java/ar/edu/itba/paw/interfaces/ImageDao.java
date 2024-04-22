package ar.edu.itba.paw.interfaces;

import java.io.File;

public interface ImageDao {
    int uploadImage (byte[] image);

    byte[]  getImage (int fkImage);
}
