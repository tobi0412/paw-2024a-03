package ar.edu.itba.paw.webapp;

public class CustomMediaType {

    //DISHES
    public static final String APPLICATION_DISHES_POST = "application/vnd.lunchbox.dishes.post.v1+json";
    public static final String APPLICATION_DISHES_UPDATE = "application/vnd.lunchbox.dishes.update.v1+json";
    public static final String APPLICATION_DISHES_UPDATE_STOCK = "application/vnd.lunchbox.dishes.update.stock.v1+json";
    public static final String APPLICATION_DISHES_UPDATE_AVAILABILITY = "application/vnd.lunchbox.dishes.update.availability.v1+json";

    //ORDERS
    public static final String APPLICATION_ORDERS_RATE = "application/vnd.lunchbox.orders.rate.v1+json";
    public static final String APPLICATION_ORDERS_UPLOAD_PAYMENT = "application/vnd.lunchbox.orders.upload.payment.v1+json";

    private CustomMediaType() {
        throw new AssertionError();
    }
}
