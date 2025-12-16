package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;

import java.time.LocalDateTime;

public class InstanceProvider {

    // User ID 2 - for reviews/orders (a customer)
    private static final int EXISTING_USER_ID = 2;
    private static final String EXISTING_USER_EMAIL = "u2@test2.com";
    private static final String EXISTING_USER_NAME = "User2";
    private static final String EXISTING_USER_LAST_NAME = "Test2";
    private static final String EXISTING_USER_PASSWORD = "1234";
    private static final String EXISTING_USER_PHONE = "55555555";

    // User ID 4 (Chef) - the user who is also a chef
    private static final int EXISTING_CHEF_ID = 4;
    private static final String EXISTING_CHEF_EMAIL = "u@test.com";
    private static final String EXISTING_CHEF_NAME = "User";
    private static final String EXISTING_CHEF_LAST_NAME = "Test";
    private static final String EXISTING_CHEF_PASSWORD = "1234";
    private static final String EXISTING_CHEF_PHONE = "44444444";
    private static final String EXISTING_ADDRESS = "ADDRESS";
    private static final int EXISTING_FK_IMAGE = 1;
    private static final String EXISTING_DESCRIPTION = "DESCRIPTION";
    private static final String EXISTING_CBU = "1234567890123456789012";

    private static final int EXISTING_NEIGHB_ID = 5;
    private static final String EXISTING_NEIGHB_NAME = "Belgrano";

    private InstanceProvider() {
        throw new AssertionError();
    }

    // Returns User ID 2 (customer/reviewer)
    public static User getUser() {
        return new User.Builder(EXISTING_USER_EMAIL, EXISTING_USER_NAME, EXISTING_USER_LAST_NAME,
                EXISTING_USER_PASSWORD, EXISTING_USER_PHONE, false)
                .userId(EXISTING_USER_ID)
                .build();
    }

    public static Neighborhood getNeighborhood() {
        return new Neighborhood.Builder(EXISTING_NEIGHB_NAME)
                .neighborhoodId(EXISTING_NEIGHB_ID)
                .build();
    }

    // Returns Chef ID 4 (with correct chef/user data)
    public static Chef getChef() {
        return new Chef.Builder(EXISTING_CHEF_EMAIL, EXISTING_CHEF_NAME, EXISTING_CHEF_LAST_NAME,
                EXISTING_CHEF_PASSWORD, EXISTING_CHEF_PHONE, true, getNeighborhood(), EXISTING_ADDRESS,
                EXISTING_FK_IMAGE, EXISTING_DESCRIPTION, true, true, EXISTING_CBU, 0.0, 0)
                .chefId(EXISTING_CHEF_ID)
                .build();
    }

    public static Order getOrder() {
        return new Order.Builder(getUser(), getChef(), LocalDateTime.of(2024, 1, 1, 0, 0, 0),
                OrderStatus.PENDING_PAYMENT, PaymentMethod.CASH, true, true, 1, false)
                .orderId(1)
                .build();
    }

    // Constantes para Category
    private static final int EXISTING_CATEGORY_ID = 5;
    private static final String EXISTING_CATEGORY_NAME = "Milanesas";

    // Constantes para Dish
    private static final int EXISTING_DISH_ID = 1;
    private static final String EXISTING_DISH_NAME = "Dish1";
    private static final String EXISTING_DISH_DESCRIPTION = "Description1";
    private static final int EXISTING_DISH_STOCK = 10;
    private static final double EXISTING_DISH_PRICE = 100.0;
    private static final int EXISTING_DISH_FK_IMAGE = 1;

    private static final int EXISTING_DISH_ID2 = 2;
    private static final String EXISTING_DISH_NAME2 = "Dish2";
    private static final String EXISTING_DISH_DESCRIPTION2 = "Description2";

    public static Category getCategory() {
        return new Category.Builder(EXISTING_CATEGORY_NAME)
                .categoryId(EXISTING_CATEGORY_ID)
                .build();
    }

    public static Dish getDish() {
        return new Dish.Builder(EXISTING_DISH_NAME, EXISTING_DISH_DESCRIPTION, EXISTING_DISH_STOCK,
                true, EXISTING_DISH_PRICE, Step.ENTRADA, getCategory(), EXISTING_DISH_FK_IMAGE, getChef(), false)
                .dishId(EXISTING_DISH_ID)
                .build();
    }

    public static Dish getDish2() {
        return new Dish.Builder(EXISTING_DISH_NAME2, EXISTING_DISH_DESCRIPTION2, EXISTING_DISH_STOCK,
                true, EXISTING_DISH_PRICE, Step.ENTRADA, getCategory(), EXISTING_DISH_FK_IMAGE, getChef(), false)
                .dishId(EXISTING_DISH_ID2)
                .build();
    }
}
