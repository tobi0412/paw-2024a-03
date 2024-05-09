package ar.edu.itba.paw.models;

import java.sql.Timestamp;
import java.util.List;

public class Order {
    private int idOrder;
    private int user;
    private int chef;
    private Timestamp date;
    private String status;
    private String payment;
    private List<OrderDetails> details;
    private User client;

    public Order(int idOrder, int user, int chef, Timestamp date, String status, String payment) {
        this.idOrder = idOrder;
        this.user = user;
        this.chef = chef;
        this.date = date;
        this.status = status;
        this.payment = payment;

    }

    public int getIdOrder() {
        return idOrder;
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
    public void setDetails(List<OrderDetails> lista){
        this.details = lista;
    }

    public List<OrderDetails> getDetails(){
        return details;
    }

    public void setClient(User user){
        this.client = user;
    }

    public User getClient() {
        return client;
    }
}
