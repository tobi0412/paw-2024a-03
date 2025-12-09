package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Category;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class CategoryDto {
    private String name;
    private URI self;

    public static CategoryDto fromCategory(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.name = category.getName();
        return dto;
    }

    public static CategoryDto fromCategory(UriInfo uriInfo, Category category) {
        CategoryDto dto = fromCategory(category);
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/categories").path(String.valueOf(category.getId())).build();
        return dto;
    }

    public String getName() { return name; }
    public URI getSelf() { return self; }
}


