package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;

import java.time.LocalDateTime;

public class InstanceProvider {

    private static final int EXISTING_ID = 2;
    private static final String EXISTING_EMAIL = "u2@test2.com";
    private static final String EXISTING_NAME = "User2";
    private static final String EXISTING_LAST_NAME = "Test2";
    private static final String EXISTING_PASSWORD = "1234";
    private static final String EXISTING_PHONE = "55555555";
    private static final boolean IS_CHEF = false;

    private static final int EXISTING_CHEF_ID = 4;
    private static final String EXISTING_ADDRESS = "ADDRESS";
    private static final int EXISTING_FK_IMAGE = 1;
    private static final String EXISTING_DESCRIPTION = "DESCRIPTION";
    private static final String EXISTING_CBU = "1234567890123456789012";


    private static final int EXISTING_NEIGHB_ID=5;
    private static final String EXISTING_NEIGHB_NAME="Belgrano";

    private InstanceProvider() {
        throw new AssertionError();
    }

    public static User getUser(){
        return new User.Builder(EXISTING_EMAIL, EXISTING_NAME, EXISTING_LAST_NAME, EXISTING_PASSWORD, EXISTING_PHONE, IS_CHEF)
                .userId(EXISTING_ID)
                .build();
    }

    public static Neighborhood getNeighborhood(){
        return new Neighborhood.Builder(EXISTING_NEIGHB_NAME)
                .neighborhoodId(EXISTING_NEIGHB_ID)
                .build();
    }

    public static Chef getChef(){
        return new Chef.Builder(EXISTING_EMAIL, EXISTING_NAME, EXISTING_LAST_NAME, EXISTING_PASSWORD, EXISTING_PHONE, true, getNeighborhood(), EXISTING_ADDRESS, EXISTING_FK_IMAGE, EXISTING_DESCRIPTION, true, true, EXISTING_CBU, 0.0, 0)
                .chefId(EXISTING_CHEF_ID)
                .build();
    }

    public static Order getOrder(){
        return new Order.Builder(getUser(), getChef(), LocalDateTime.of(2024, 1, 1, 0, 0, 0), OrderStatus.PENDING_PAYMENT, PaymentMethod.CASH, true, true, 1, false)
                .orderId(1)
                .build();
    }
}
