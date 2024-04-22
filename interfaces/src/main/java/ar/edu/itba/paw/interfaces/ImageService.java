package ar.edu.itba.paw.interfaces;


public interface ImageService {
    int uploadImage (byte[] image);

    byte[] getImage (int fkImage);
}
