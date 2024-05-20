package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.OrderDao;
import ar.edu.itba.paw.interfaces.OrderStatusDao;
import ar.edu.itba.paw.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    public List<Order> getOrders(int userId) {
        TypedQuery<Order> query = em.createQuery("from Order where user.id = :id", Order.class);
        query.setParameter("id", userId);
        return query.getResultList();
    }


    // TODO: CHECK
    @Override
    public List<Order> getOrdersByFkOrderPayment(int userId, OrderStatus status) {
        TypedQuery<Order> query = em.createQuery("FROM Order o WHERE o.user.id = :userId AND o.status = :code", Order.class);
        query.setParameter("userId", userId);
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
        // todo: lanzar excepcion
        Order o = getOrderById(idOrder).orElse(null);
        if(o!=null){
            o.setStatus(newStatus);
            em.merge(o);
        }

    }

}
