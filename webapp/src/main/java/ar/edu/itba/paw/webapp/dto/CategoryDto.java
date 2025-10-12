package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Category;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class CategoryDto {
    private int id;
    private String name;
    private Integer count; // opcional
    private URI self;

    public static CategoryDto fromCategory(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.id = category.getId();
        dto.name = category.getName();
        dto.count = category.getCant();
        return dto;
    }

    public static CategoryDto fromCategory(UriInfo uriInfo, Category category) {
        CategoryDto dto = fromCategory(category);
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/categories").path(String.valueOf(dto.id)).build();
        return dto;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Integer getCount() { return count; }
    public URI getSelf() { return self; }
}


