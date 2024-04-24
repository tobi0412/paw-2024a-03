package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.Map;

public class Order {
    private int id_order;
    private int user;

    private int chef;
    private Timestamp date;
    private String status;
    private String payment;

    public Order(int id_order, int user,int chef, Timestamp date, String status, String payment) {
        this.id_order = id_order;
        this.user = user;
        this.chef = chef;
        this.date = date;
        this.status = status;
        this.payment = payment;

    }

    public int getId_order() {
        return id_order;
    }

    public int getUser() {
        return user;
    }

    public int getChef() {
        return chef;
    }

    public Timestamp getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public String getPayment() {
        return payment;
    }
}
