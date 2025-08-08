package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.models.Category;

public class CategoryDto {
    private int id;
    private String name;
    private Integer count; // opcional
    private String self;

    public static CategoryDto fromModel(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.id = category.getId();
        dto.name = category.getName();
        dto.count = category.getCant();
        dto.self = "/api/categories/" + dto.id;
        return dto;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Integer getCount() { return count; }
    public String getSelf() { return self; }
}


