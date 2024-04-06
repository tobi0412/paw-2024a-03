package ar.edu.itba.paw.models;

public class Image {
    private long id_image;

    private byte[] bytes;

    public Image(long id_image, byte[] bytes) {
        this.id_image = id_image;
        this.bytes = bytes;
    }

    public long getId_image() {
        return id_image;
    }

    public byte[] getBytes() {
        return bytes;
    }
}
