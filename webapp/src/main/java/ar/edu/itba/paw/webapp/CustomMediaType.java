package ar.edu.itba.paw.webapp;

public class CustomMediaType {

    public static final String APPLICATION_DISHES_UPDATE = "application/vnd.lunchbox.dishes.update.v1+json";
    public static final String APPLICATION_DISHES_UPDATE_STOCK = "application/vnd.lunchbox.dishes.update.stock.v1+json";
    public static final String APPLICATION_DISHES_UPDATE_AVAILABILITY = "application/vnd.lunchbox.dishes.update.availability.v1+json";


    private CustomMediaType() {
        throw new AssertionError();
    }
}
