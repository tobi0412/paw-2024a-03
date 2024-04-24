package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.OrderStatusDao;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.OrderStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
public class OrderStatusJdbc implements OrderStatusDao {

    private static final RowMapper<OrderStatus> ROW_MAPPER= (rs, rowNum) -> new OrderStatus(
            rs.getInt("code"),
            rs.getString("status")
    );
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public OrderStatusJdbc(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Override
    public List<OrderStatus> getAllOrderStatus() {
        final List<OrderStatus> list = jdbcTemplate.query("select * from order_status", ROW_MAPPER);
        return list;
    }

    @Override
    public OrderStatus getOrderStatus(int code) {
        String sql= "select * from order_status where code = ?";
        return jdbcTemplate.queryForObject(sql, ROW_MAPPER, code);
    }
}
