package ar.edu.itba.paw.models;

public class Image {
    private int id_image;

    private byte[] bytes;

    public Image(int id_image, byte[] bytes) {
        this.id_image = id_image;
        this.bytes = bytes;
    }

    public int getId_image() {
        return id_image;
    }

    public byte[] getBytes() {
        return bytes;
    }
}
