package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Image;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class ImageDto {
    private int id;
    private URI contentUrl; // link al recurso binario

    public static ImageDto fromImage(Image img) {
        ImageDto dto = new ImageDto();
        dto.id = img.getIdImage();
        return dto;
    }

    public static ImageDto fromImage(UriInfo uriInfo, Image img) {
        ImageDto dto = fromImage(img);
        dto.contentUrl = uriInfo.getBaseUriBuilder()
                .path("api/images").path(String.valueOf(dto.id)).build();
        return dto;
    }

    public int getId() { return id; }
    public URI getContentUrl() { return contentUrl; }
}


