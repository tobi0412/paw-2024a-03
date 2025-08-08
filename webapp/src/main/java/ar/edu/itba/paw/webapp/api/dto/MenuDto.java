package ar.edu.itba.paw.webapp.api.dto;

import ar.edu.itba.paw.models.Menu;

import java.util.List;
import java.util.stream.Collectors;

public class MenuDto {
    private List<DishDto> entries;
    private List<DishDto> mainDishes;
    private List<DishDto> desserts;

    public static MenuDto fromModel(Menu menu) {
        MenuDto dto = new MenuDto();
        if (menu.getEntries() != null) {
            dto.entries = menu.getEntries().stream().map(DishDto::fromModel).collect(Collectors.toList());
        }
        if (menu.getMainDishes() != null) {
            dto.mainDishes = menu.getMainDishes().stream().map(DishDto::fromModel).collect(Collectors.toList());
        }
        if (menu.getDesserts() != null) {
            dto.desserts = menu.getDesserts().stream().map(DishDto::fromModel).collect(Collectors.toList());
        }
        return dto;
    }

    public List<DishDto> getEntries() { return entries; }
    public List<DishDto> getMainDishes() { return mainDishes; }
    public List<DishDto> getDesserts() { return desserts; }
}


