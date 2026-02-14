package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.OrderDetailsDao;
import ar.edu.itba.paw.models.*;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.List;

@Repository
public class OrderDetailsDaoJPA implements OrderDetailsDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public OrderDetails create(Order order, Dish dish, int quantity) {
        String sql = "INSERT INTO order_detail (id_order, id_dish, quantity) VALUES (?, ?, ?)";
        Query query = em.createNativeQuery(sql);

        query.setParameter(1, order.getIdOrder());
        query.setParameter(2, dish.getId());
        query.setParameter(3, quantity);
        query.executeUpdate();
        return new OrderDetails(order, dish, quantity);
    }

    @Override
    public void create(Order order, Dish[] dish, int[] quantity) {
        for (int i = 0; i < dish.length; i++) {
            create(order, dish[i], quantity[i]);
        }
    }

    @Override
    public List<OrderDetails> getOrderDetails(int idOrder) {
        TypedQuery<OrderDetails> query = em.createQuery(
                "SELECT o FROM OrderDetails o JOIN FETCH o.dish WHERE o.order.idOrder = :orderId", OrderDetails.class);
        query.setParameter("orderId", idOrder);
        return query.getResultList();
    }
}
