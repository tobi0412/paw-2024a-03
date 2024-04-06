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

    private static final RowMapper<Dish> ROW_MAPPER = (rs, rowNum) -> new Dish(
            rs.getLong("dish_id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getInt("stock"),
            rs.getBoolean("status"),
            rs.getDouble("price"),
            rs.getString("phone"),
            rs.getString("mail"),
            rs.getInt("fk_step"),
            rs.getInt("fk_category"),
            rs.getInt("fk_image"),
            rs.getInt("fk_neighborhood")
    );
    private final JdbcTemplate jdbcTemplate;

    private final SimpleJdbcInsert simpleJdbcInsert;
    @Autowired
    public DishDaoJdbc(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(ds)
                .usingGeneratedKeyColumns("plato_id")
                .withTableName("plato");
    }

    @Override
    public Dish create( String name, int category, String description, int stock, boolean status, Double price, int step, String mail, String phone, int neighborhood, int image) {
        // TODO: CARGAR IMAGEN Y SUBIR EL ID

        Map<String, Object> dishData = new HashMap<>();
        dishData.put("name", name);
        dishData.put("description", description);
        dishData.put("stock", stock);
        dishData.put("status", status);
        dishData.put("price", price);
        dishData.put("phone", phone);
        dishData.put("mail", mail);
        dishData.put("fk_step", step);
        dishData.put("fk_category", category);
        dishData.put("fk_image", image);
        dishData.put("fk_neighborhood", neighborhood);

        final Number generatedId = simpleJdbcInsert.executeAndReturnKey(dishData);
        return new Dish(generatedId.longValue(), name, description, stock, status, price,phone, mail,step, category, image, neighborhood);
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
    public List<Dish> getDishByNeighborhood(long[] fkBarrio) {
        return null;
    }

    @Override
    public List<Dish> getDishByCategory(String category) {
        final List<Dish> list = jdbcTemplate.query("SELECT * from plato WHERE categoria = ?", new Object[] { category }, ROW_MAPPER);
        return list;
    }
}
