package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.OrderDetailsDao;
import ar.edu.itba.paw.models.Order;
import ar.edu.itba.paw.models.OrderDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class OrderDetailsDaoJdbc implements OrderDetailsDao {
    private static final RowMapper<OrderDetails> ROW_MAPPER = (rs, rowNum) -> new OrderDetails(
            rs.getInt("id_order"),
            rs.getInt("id_dish"),
            rs.getInt("quantity"),
            rs.getString("name"),
            rs.getDouble("price")

    );

    private final JdbcTemplate jdbcTemplate;

    private final SimpleJdbcInsert simpleJdbcInsert;

    @Autowired
    public OrderDetailsDaoJdbc(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(ds)
                .withTableName("order_detail");
    }

    @Override
    public OrderDetails create(int id_order, int id_dish, int quantity) {
        Map<String, Object> orderDetailsData = new HashMap<>();
        orderDetailsData.put("id_order", id_order);
        orderDetailsData.put("id_dish", id_dish);
        orderDetailsData.put("quantity", quantity);
        simpleJdbcInsert.execute(orderDetailsData);
        String sql = "SELECT id_order,id_dish,quantity,name,price FROM order_detail NATURAL JOIN dish WHERE id_order = ? AND id_dish = ?";
        return jdbcTemplate.queryForObject(sql, ROW_MAPPER, id_order, id_dish);
    }
    @Override
    public void create(int id_order, int[] id_dish, int[] quantity) {
        String sql = "INSERT INTO order_detail (id_order, id_dish, quantity) VALUES (?, ?, ?)";

        try {
            jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
                @Override
                public void setValues(PreparedStatement preparedStatement, int i) throws SQLException {
                    preparedStatement.setInt(1, id_order);
                    preparedStatement.setInt(2, id_dish[i]);
                    preparedStatement.setInt(3, quantity[i]);
                }

                @Override
                public int getBatchSize() {
                    return id_dish.length;
                }
            });
        } catch (DataAccessException e) {
            System.out.println("No pude insertar yentre al catch");
        }
    }


    @Override
    public List<OrderDetails> getOrderDetails(int id_order) {
        String sql = "SELECT id_order,id_dish,quantity,name,price FROM order_detail NATURAL JOIN dish WHERE id_order = ?";
        return jdbcTemplate.query(sql, ROW_MAPPER, id_order);
    }
}
