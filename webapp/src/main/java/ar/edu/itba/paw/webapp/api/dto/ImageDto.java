package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.models.Image;

public class ImageDto {
    private int id;
    private String contentUrl; // link al recurso binario

    public static ImageDto fromModel(Image img) {
        ImageDto dto = new ImageDto();
        dto.id = img.getIdImage();
        dto.contentUrl = "/api/images/" + dto.id;
        return dto;
    }

    public int getId() { return id; }
    public String getContentUrl() { return contentUrl; }
}


