package ar.edu.itba.paw.webapp;

public class CustomMediaType {

    // DISHES
    public static final String APPLICATION_DISHES_AVAILABLE = "application/vnd.lunchbox.dishes.available.v1+json";
    public static final String APPLICATION_DISHES_ALL = "application/vnd.lunchbox.dishes.all.v1+json";
    // USERS
    public static final String APPLICATION_USERS_PASSWORD_RESET_REQUEST = "application/vnd.lunchbox.users.password.reset.request.v1+json";
    public static final String APPLICATION_USERS_PASSWORD_RESET = "application/vnd.lunchbox.users.password.reset.v1+json";
    public static final String APPLICATION_USERS_TOKEN_VALIDATION = "application/vnd.lunchbox.users.token.validation.v1+json";


    private CustomMediaType() {
        throw new AssertionError();
    }
}
