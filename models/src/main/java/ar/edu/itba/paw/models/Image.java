package ar.edu.itba.paw.models;

import javax.persistence.*;

@Entity
@Table(name="image")
public class Image {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "image_id_image_seq")
    @Column(name="id_image", nullable = false)
    @SequenceGenerator(sequenceName = "image_id_image_seq", name = "image_id_image_seq", allocationSize = 1)
    private int idImage;

    @Column(nullable = false)
    private byte[] bytes;

    public Image() {
        // Just for Hibernate
    }
    public Image( byte[] bytes) {
        this.bytes = bytes;
    }

    public int getIdImage() {
        return idImage;
    }

    public byte[] getBytes() {
        return bytes;
    }
}
