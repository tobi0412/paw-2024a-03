package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.List;

@Entity
@Table(name="orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "orders_id_seq")
    @Column(name="id_order", nullable = false)
    @SequenceGenerator(sequenceName = "orders_id_seq", name = "orders_id_seq", allocationSize = 1)
    private int idOrder;

    @ManyToOne
    @JoinColumn(name = "fk_user", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "fk_chef", nullable = false)
    private Chef chef;

    @Column(nullable = false)
    private Timestamp date;

    @Column(name="fk_code_payment", nullable = false)
    @Enumerated(EnumType.STRING)
    private String status;

    @OneToMany(mappedBy = "order_detail")
    private List<OrderDetails> details;


    public Order(){
        // Just for Hibernate
    }

    public Order(User user, Chef chef, Timestamp date, String status) {
        this.user = user;
        this.chef = chef;
        this.date = date;
        this.status = status;
    }

    public int getIdOrder() {
        return idOrder;
    }

    public User getUser() {
        return user;
    }

    public Chef getChef() {
        return chef;
    }

    public Timestamp getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public void setDetails(List<OrderDetails> lista){
        this.details = lista;
    }

    public List<OrderDetails> getDetails(){
        return details;
    }

    public void setUser(User user){
        this.user = user;
    }

}
