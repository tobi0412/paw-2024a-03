package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.OrderDao;
import ar.edu.itba.paw.models.*;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderDaoJPA implements OrderDao {

    @PersistenceContext
    private EntityManager em;
    @Override
    public Order create(User user, Chef chef, Timestamp date) {
        final Order order = new Order(user,chef,date,OrderStatus.PENDING_CONFIRMATION ,null);
        em.persist(order);
        return order;
    }

    @Override
    public List<Order> getOrders(User user) {
        TypedQuery<Order> query = em.createQuery("from Order where user = :user ORDER BY date DESC ", Order.class);
        query.setParameter("user", user);
        return query.getResultList();
    }


    @Override
    public List<Order> getOrdersFromUserByFkOrderPayment(User user, OrderStatus status) {
        TypedQuery<Order> query = em.createQuery("FROM Order o WHERE o.user = :user AND o.status = :code ORDER BY date DESC", Order.class);
        query.setParameter("user", user);
        query.setParameter("code", status);
        return query.getResultList();
    }


    @Override
    public List<Order> getOrdersFromChefByFkOrderPayment(Chef chef, OrderStatus status) {
        TypedQuery<Order> query = em.createQuery("FROM Order o WHERE o.chef = :chef AND o.status = :code ORDER BY date DESC", Order.class);
        query.setParameter("chef", chef);
        query.setParameter("code", status);
        return query.getResultList();
    }


    @Override
    public Optional<Order> getOrderById(int id) {
        TypedQuery<Order> query = em.createQuery("from Order where id = :id", Order.class);
        query.setParameter("id", id);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public void updatePaymentStatus(int idOrder, OrderStatus newStatus) {
        Order o = getOrderById(idOrder).orElse(null);
        if(o!=null){
            o.setStatus(newStatus);
        }
    }

}
