package ar.edu.itba.paw.interfaces;


public interface ImageDao {
    int uploadImage (byte[] image);

    byte[] getImage (int fkImage);
}
