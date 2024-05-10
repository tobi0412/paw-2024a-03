package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.OrderDao;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class OrderDaoJdbc implements OrderDao {

    private static final RowMapper<Order> ROW_MAPPER = (rs, rowNum) -> new Order(
            rs.getInt("id_order"),
            rs.getInt("fk_user"),
            rs.getInt("fk_chef"),
            rs.getTimestamp("date"),
            rs.getString("status"),
            rs.getString("payment")

    );



    private final JdbcTemplate jdbcTemplate;

    private final SimpleJdbcInsert simpleJdbcInsert;

    @Autowired
    public OrderDaoJdbc(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(ds)
                .usingGeneratedKeyColumns("id_order")
                .withTableName("orders");
    }

    @Override
    public Order create( int user, int chef,  Timestamp date, String payment) {
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("fk_user", user);
        orderData.put("fk_chef", chef);
        orderData.put("date", date);
        orderData.put("payment", payment);
        orderData.put("fk_code_payment", 1);
        final Number generatedId = simpleJdbcInsert.executeAndReturnKey(orderData);
        return new Order((Integer) generatedId, user, chef, date,"Pendiente de confirmación", payment);
    }

    @Override
    public List<Order> getOrders(int user_id) {
        String sql = "SELECT o.id_order,o.fk_user,o.fk_chef,o.date,o.payment,s.status FROM orders o INNER JOIN order_status s ON o.fk_code_payment = s.code WHERE fk_user = ? AND fk_code_payment <> 2 ORDER BY date DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER, user_id);
    }

    // TODO: ver si esta bien aca
    @Override
    public String getCookName(int chef) {
        String sql = "SELECT CONCAT(first_name, ' ', last_name) AS full_name FROM users WHERE id_user = ?";
        return jdbcTemplate.queryForObject(sql, String.class, chef);
    }

    @Override
    public Timestamp getDate(int id_order) {
        String sql = "SELECT date FROM orders WHERE id_order = ?";
        return jdbcTemplate.queryForObject(sql, Timestamp.class, id_order);
    }

    @Override
    public String getStatus(int id_order) {
        String sql = "SELECT s.status FROM orders o INNER JOIN order_status s ON o.fk_code_payment = s.code WHERE id_order = ?";
        return jdbcTemplate.queryForObject(sql, String.class, id_order);
    }

    @Override
    public List<Order> getOrdersByFkOrderPayment(int user_id, int fk){
        String sql = "SELECT o.id_order,o.fk_user,o.fk_chef,o.date,o.payment,s.status FROM orders o INNER JOIN order_status s ON o.fk_code_payment = s.code WHERE fk_chef = ? AND o.fk_code_payment = ? ORDER BY o.fk_code_payment ASC";
        return jdbcTemplate.query(sql, ROW_MAPPER, user_id, fk);
    }

    @Override
    public Optional<Order> getOrderById(int id) {
        final List<Order> list = jdbcTemplate.query("SELECT o.id_order,o.fk_user,o.fk_chef,o.date,o.payment,s.status from orders o INNER JOIN order_status s ON o.fk_code_payment = s.code WHERE id_order = ?", new Object[] { id }, ROW_MAPPER);
        return list.stream().findFirst();
    }

    @Override
    public void updatePaymentStatus(int id_order, int new_status) {
        String sql = "UPDATE orders SET fk_code_payment = ? WHERE id_order = ?";
        jdbcTemplate.update(sql, new_status, id_order);
    }
}
