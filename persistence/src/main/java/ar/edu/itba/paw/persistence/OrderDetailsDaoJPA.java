package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.OrderDetailsDao;
import ar.edu.itba.paw.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class OrderDetailsDaoJPA implements OrderDetailsDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public OrderDetails create(Order order, Dish dish, int quantity) {
//        System.out.println("Creo el detalle de la orden: "+ order.getIdOrder()+" dish: "+dish.getName()+" cant: "+quantity);
//        final OrderDetails orderDetails = new OrderDetails(order,dish,quantity);
//        em.persist(orderDetails);
//        System.out.println("Ya persisti");
//        return orderDetails;
        String sql = "INSERT INTO order_detail (id_order, id_dish, quantity) VALUES (?, ?, ?)";
        Query query = em.createNativeQuery(sql);

        query.setParameter(1, order.getIdOrder());
        query.setParameter(2, dish.getId());
        query.setParameter(3, quantity);
        query.executeUpdate();
        return new OrderDetails(order,dish,quantity);
    }
    @Override
    public void create(Order order, Dish[] dish, int[] quantity) {
        for(int i = 0; i< dish.length;i++){
            create(order,dish[i],quantity[i]);
        }
    }

    @Override
    public List<OrderDetails> getOrderDetails(int idOrder) {
        TypedQuery<OrderDetails> query = em.createQuery("FROM OrderDetails o WHERE o.order.idOrder = :orderId", OrderDetails.class);
        query.setParameter("orderId", idOrder);
        return query.getResultList();
    }
}
