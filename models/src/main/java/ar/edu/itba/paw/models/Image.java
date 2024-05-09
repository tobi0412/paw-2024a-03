package ar.edu.itba.paw.models;

public class Image {
    private int idImage;

    private byte[] bytes;

    public Image(int idImage, byte[] bytes) {
        this.idImage = idImage;
        this.bytes = bytes;
    }

    public int getIdImage() {
        return idImage;
    }

    public byte[] getBytes() {
        return bytes;
    }
}
