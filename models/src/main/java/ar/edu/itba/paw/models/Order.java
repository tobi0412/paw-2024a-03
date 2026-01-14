package ar.edu.itba.paw.models;

import javax.persistence.*;
import javax.persistence.Convert;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name="orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "orders_id_order_seq")
    @Column(name="id_order", nullable = false)
    @SequenceGenerator(sequenceName = "orders_id_order_seq", name = "orders_id_order_seq", allocationSize = 1)
    private int idOrder;

    @ManyToOne
    @JoinColumn(name = "fk_user", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "fk_chef", nullable = false)
    private Chef chef;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(name="fk_code_payment", nullable = false)
    @Convert(converter = OrderStatusConverter.class)
    private OrderStatus status;

    @Column(name="fk_method_payment")
    @Enumerated(EnumType.ORDINAL)
    private PaymentMethod paymentMethod;

    @Column(nullable = false)
    private boolean paid;

    @Column(nullable = false)
    private boolean confirmed;

    @Transient
    private List<OrderDetails> details;

    @Column(nullable = true,name="fk_image_payment")
    private Integer fkImagePayment;

    @Column(nullable = false)
    private boolean rated;

    public Order(){
        // Just for Hibernate
    }

    public Order(User user, Chef chef, LocalDateTime date, OrderStatus status, List<OrderDetails> details, PaymentMethod paymentMethod,boolean paid,boolean confirmed, Integer fkImagePayment, boolean rated) {
        this.user = user;
        this.chef = chef;
        this.date = date;
        this.status = status;
        this.details = details;
        this.paymentMethod=paymentMethod;
        this.paid=paid;
        this.confirmed=confirmed;
        this.fkImagePayment=fkImagePayment;
        this.rated = rated;
    }
    public Order(User user, Chef chef, LocalDateTime date, OrderStatus status,PaymentMethod paymentMethod,boolean paid,boolean confirmed, Integer fkImagePayment) {
        new Order(user,chef,date,status,null,paymentMethod,paid,confirmed,fkImagePayment, false);
    }

    public Order(User user, Chef chef, LocalDateTime date,OrderStatus status){
        new Order(user,chef,date,status,null,false,false,null);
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

    public LocalDateTime getDate() {
        return date;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus o) {
        this.status=o;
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

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }

    public Integer getFkImagePayment() {
        return fkImagePayment;
    }

    public void setFkImagePayment(Integer fkImagePayment) {
        this.fkImagePayment = fkImagePayment;
    }

    public boolean isRated() {
        return rated;
    }

    public void setRated(boolean rated) {
        this.rated = rated;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idOrder);
    }

    @Override
    public boolean equals(Object obj) {
        if(obj instanceof Order)
            return idOrder==(((Order)obj).idOrder);
        return false;
    }

    public static class Builder{
        private int idOrder;
        private User user;
        private Chef chef;
        private LocalDateTime date;
        private OrderStatus status;
        private PaymentMethod paymentMethod;
        private boolean paid;
        private boolean confirmed;
        private Integer fkImagePayment;
        private boolean rated;

        public Builder(User user, Chef chef, LocalDateTime date, OrderStatus status, PaymentMethod paymentMethod,boolean paid,boolean confirmed, Integer fkImagePayment, boolean rated) {
            this.user = user;
            this.chef = chef;
            this.date = date;
            this.status = status;
            this.paymentMethod=paymentMethod;
            this.paid=paid;
            this.confirmed=confirmed;
            this.fkImagePayment=fkImagePayment;
            this.rated = rated;
        }

        public Builder orderId(int idOrder){
            this.idOrder=idOrder;
            return this;
        }

        public Order build(){
            Order order = new Order();
            order.idOrder=idOrder;
            order.user = user;
            order.chef = chef;
            order.date = date;
            order.status = status;
            order.paymentMethod=paymentMethod;
            order.paid=paid;
            order.confirmed=confirmed;
            order.fkImagePayment=fkImagePayment;
            order.rated = rated;
            return order;
        }
    }

}
