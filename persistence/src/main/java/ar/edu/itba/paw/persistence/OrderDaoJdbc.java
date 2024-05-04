package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.OrderDao;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.Order;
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
    public Order create( int user, int chef, String status, Timestamp date, String payment) {
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("fk_user", user);
        orderData.put("fk_chef", chef);
        orderData.put("status", status);
        orderData.put("date", date);
        orderData.put("payment", payment);
        final Number generatedId = simpleJdbcInsert.executeAndReturnKey(orderData);
        return new Order((Integer) generatedId, user, chef, date, status, payment);
    }

    @Override
    public List<Order> getOrders(int user_id) {
        String sql = "SELECT * FROM orders WHERE fk_user = ? ORDER BY date DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER, user_id);
    }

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
        String sql = "SELECT status FROM orders WHERE id_order = ?";
        return jdbcTemplate.queryForObject(sql, String.class, id_order);
    }

    @Override
    public List<Order> getSales(int user_id){
        String sql = "SELECT * FROM orders WHERE fk_chef = ? ORDER BY date DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER, user_id);
    }

    @Override
    public void updatePaymentStatus(int id_order, int new_status) {
        String sql = "UPDATE dish SET status = ? WHERE id_dish = ?";
        jdbcTemplate.update(sql, new_status, id_order);
    }
}
