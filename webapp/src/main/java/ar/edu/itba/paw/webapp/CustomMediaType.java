package ar.edu.itba.paw.webapp;

public class CustomMediaType {

    // DISHES
    public static final String APPLICATION_DISHES_POST = "application/vnd.lunchbox.dishes.post.v1+json";
    public static final String APPLICATION_DISHES_UPDATE = "application/vnd.lunchbox.dishes.update.v1+json";
    public static final String APPLICATION_DISHES_UPDATE_STOCK = "application/vnd.lunchbox.dishes.update.stock.v1+json";
    public static final String APPLICATION_DISHES_UPDATE_AVAILABILITY = "application/vnd.lunchbox.dishes.update.availability.v1+json";

    // CATEGORIES
    public static final String APPLICATION_CATEGORIES_QUANTITY = "application/vnd.lunchbox.categories.quantity.v1+json";

    // NEIGHBORHOODS
    public static final String APPLICATION_NEIGHBORHOODS_QUANTITY = "application/vnd.lunchbox.neighborhoods.quantity.v1+json";

    // CHEFS
    public static final String APPLICATION_CHEFS_DISHES = "application/vnd.lunchbox.chefs.dishes.v1+json";
    public static final String APPLICATION_CHEFS_REVIEWS = "application/vnd.lunchbox.chefs.reviews.v1+json";

    // USERS
    public static final String APPLICATION_USERS_ORDERS = "application/vnd.lunchbox.users.orders.v1+json";
    public static final String APPLICATION_USERS_PASSWORD_RESET_REQUEST = "application/vnd.lunchbox.users.password.reset.request.v1+json";
    public static final String APPLICATION_USERS_PASSWORD_RESET = "application/vnd.lunchbox.users.password.reset.v1+json";
    public static final String APPLICATION_USERS_TOKEN_VALIDATION = "application/vnd.lunchbox.users.token.validation.v1+json";

    // ORDERS
    public static final String APPLICATION_CHEFS_SALES = "application/vnd.lunchbox.chefs.sales.v1+json";
    public static final String APPLICATION_CHEFS_SALES_COUNTS = "application/vnd.lunchbox.chefs.sales.counts.v1+json";
    public static final String APPLICATION_ORDERS_RATE = "application/vnd.lunchbox.orders.rate.v1+json";
    public static final String APPLICATION_ORDERS_UPLOAD_PAYMENT = "application/vnd.lunchbox.orders.upload.payment.v1+json";
    public static final String APPLICATION_ORDERS_UPLOAD_RECEIPT = "application/vnd.lunchbox.orders.upload.receipt.v1+json";
    public static final String APPLICATION_ORDERS_UPDATE_STATUS = "application/vnd.lunchbox.orders.update.status.v1+json";
    public static final String APPLICATION_ORDERS_REJECT_PAYMENT = "application/vnd.lunchbox.orders.reject.payment.v1+json";

    private CustomMediaType() {
        throw new AssertionError();
    }
}
