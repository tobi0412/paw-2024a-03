package ar.edu.itba.paw.models;

import java.util.List;

public class Menu {

    List<Dish> entries;
    List<Dish> mainDishes;
    List<Dish> desserts;

    public Menu(List<Dish> entries, List<Dish> mainDishes, List<Dish> desserts) {
        this.entries = entries;
        this.mainDishes = mainDishes;
        this.desserts = desserts;
    }

    public List<Dish> getEntries() {
        return entries;
    }

    public List<Dish> getMainDishes() {
        return mainDishes;
    }

    public List<Dish> getDesserts() {
        return desserts;
    }

    public void setEntries(List<Dish> entries) {
        this.entries = entries;
    }

    public void setMainDishes(List<Dish> mainDishes) {
        this.mainDishes = mainDishes;
    }

    public void setDesserts(List<Dish> desserts) {
        this.desserts = desserts;
    }
}
