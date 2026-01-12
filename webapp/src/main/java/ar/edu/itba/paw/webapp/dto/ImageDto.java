package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Image;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class ImageDto {
    private URI contentUrl; // link al recurso binario

    public static ImageDto fromImage(Image img) {
        ImageDto dto = new ImageDto();
        return dto;
    }

    public static ImageDto fromImage(UriInfo uriInfo, Image img) {
        ImageDto dto = fromImage(img);
        dto.contentUrl = uriInfo.getBaseUriBuilder()
                .path("api/images").path(String.valueOf(img.getIdImage())).build();
        return dto;
    }

    public static ImageDto fromId(UriInfo uriInfo, int imageId) {
        ImageDto dto = new ImageDto();
        dto.contentUrl = uriInfo.getBaseUriBuilder()
                .path("api/images").path(String.valueOf(imageId)).build();
        return dto;
    }

    public URI getContentUrl() { return contentUrl; }
}


