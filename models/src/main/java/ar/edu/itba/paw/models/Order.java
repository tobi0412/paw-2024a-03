package ar.edu.itba.paw.models;

import java.sql.Timestamp;

public class Order {
    private int id_order;
    private int user;
    private Timestamp date;
    private String status;
    private String payment;

    public Order(int id_order, int user, Timestamp date, String status, String payment) {
        this.id_order = id_order;
        this.user = user;
        this.date = date;
        this.status = status;
        this.payment = payment;
    }
}
