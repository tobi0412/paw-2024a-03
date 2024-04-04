package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.DishDao;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class DishDaoJdbc implements DishDao {

    private static final RowMapper<Dish> ROW_MAPPER = (rs, rowNum) -> new Dish(rs.getLong("plato_id"), rs.getString("nombre"), rs.getString("categoria"), rs.getString("descripcion"), rs.getInt("stock"), rs.getBoolean("estado"), rs.getDouble("precio"), rs.getString("paso"), rs.getString("mail"), rs.getString("telefono"));
    private final JdbcTemplate jdbcTemplate;

    private final SimpleJdbcInsert simpleJdbcInsert;
    @Autowired
    public DishDaoJdbc(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(ds)
                .usingGeneratedKeyColumns("nombre, categoria, descripcion, stock, estado, precio, paso, mail, telefono")
                .withTableName("plato");
    }

    @Override
    public Dish create( String name, String category, String description, int stock, boolean status, Double price, String step, String mail, String phone) {
        Map<String, Object> dishData = new HashMap<>();
        dishData.put("nombre", name);
        dishData.put("categoria", category);
        dishData.put("descripcion", description);
        dishData.put("stock", stock);
        dishData.put("estado", status);
        dishData.put("precio", price);
        dishData.put("paso", step);
        dishData.put("mail", mail);
        dishData.put("telefono", phone);

        final Number generatedId = simpleJdbcInsert.executeAndReturnKey(dishData);
        return new Dish(generatedId.longValue(), name, category, description, stock, status, price, step, mail, phone);
    }

    @Override
    public List<Dish> getDishes() {
        final List<Dish> list = jdbcTemplate.query("SELECT * from plato ", ROW_MAPPER);
        return list;
    }

    @Override
    public Optional<Dish> getDishById(long dish_id) {
        final List<Dish> list = jdbcTemplate.query("SELECT * from plato WHERE plato_id = ?", new Object[] { dish_id }, ROW_MAPPER);
        return list.stream().findFirst();
    }

    //TODO ver bien el parametro de barrio
    @Override
    public List<Dish> getDishByNeighbourhood(long[] fkBarrio) {
        return null;
    }

    @Override
    public List<Dish> getDishByCategory(String category) {
        final List<Dish> list = jdbcTemplate.query("SELECT * from plato WHERE categoria = ?", new Object[] { category }, ROW_MAPPER);
        return list;
    }
}
