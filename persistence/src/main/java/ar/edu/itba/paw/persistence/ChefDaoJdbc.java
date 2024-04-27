package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ChefDao;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ChefDaoJdbc implements ChefDao {
    private static final RowMapper<Chef> ROW_MAPPER = (rs, rowNum) -> new Chef(
            rs.getInt("id_user"),
            rs.getString("first_name"),
            rs.getString("last_name"),
            rs.getString("email"),
            rs.getInt("phone_number"),
            rs.getString("password"),
            rs.getBoolean("is_chef"),
            rs.getInt("fk_neighborhood"),
            rs.getString("address"),
            rs.getInt("fk_image"),
            rs.getString("description")
    );


    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    @Autowired
    public ChefDaoJdbc(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(ds)
                        .withTableName("chef");
    }




    @Override
    public void registerChef(int id_user, int fk_neighborhood, String address, int fk_image, String description) {
        Map<String, Object> dishData = new HashMap<>();
        dishData.put("id_chef", id_user);
        dishData.put("description", description);
        dishData.put("address", address);
        dishData.put("fk_neighborhood", fk_neighborhood);
        dishData.put("fk_image", fk_image);

        simpleJdbcInsert.execute(dishData);
    }

    @Override
    public List<Chef> getChefs(){
        String sql = "SELECT * FROM chef c INNER JOIN users s on c.id_chef = s.id_user";
        return jdbcTemplate.query(sql, ROW_MAPPER);

    }
/*rs.getInt("id_user"),
            rs.getString("first_name"),
            rs.getString("last_name"),
            rs.getString("email"),
            rs.getInt("phone_number"),
            rs.getString("password"),
            rs.getBoolean("is_chef"),
            rs.getInt("fk_neighborhood"),
            rs.getString("address"),
            rs.getInt("fk_image"),
            rs.getString("description")*/
//     id_chef | address | fk_neighborhood | description | fk_image | first_name | last_name | email | phone_number | id_user | password | rol | is_chef | id_dish | name | description | stock | status | price | fk_step | fk_category | fk_image | fk_user | deleted
    @Override
    public List<Chef> getChefsByCategory(int[] fk_cat) {
        String sql = "SELECT DISTINCT s.id_user, s.last_name, s.first_name, s.email, s.phone_number, s.password, s.is_chef, c.fk_neighborhood, c.address, c.fk_image, c.description FROM chef c INNER JOIN users s on c.id_chef = s.id_user INNER JOIN dish d ON d.fk_user = c.id_chef WHERE d.fk_category IN"+ getCategories(fk_cat) +" AND d.deleted = false AND d.status = true";
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    @Override
    public List<Chef> getChefsByNeighborhood(int[] fk_neigh) {
        String sql = "SELECT DISTINCT s.id_user, s.last_name, s.first_name, s.email, s.phone_number, s.password, s.is_chef, c.fk_neighborhood, c.address, c.fk_image, c.description FROM chef c INNER JOIN users s on c.id_chef = s.id_user WHERE c.fk_neighborhood IN"+ getNeighborhoods(fk_neigh);
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    @Override
    public List<Chef> getChefsByCategoryAndNeighborhood(int[] fk_cat, int[] fk_neigh) {
        String sql = "SELECT DISTINCT s.id_user, s.last_name, s.first_name, s.email, s.phone_number, s.password, s.is_chef, c.fk_neighborhood, c.address, c.fk_image, c.description FROM chef c INNER JOIN users s on c.id_chef = s.id_user INNER JOIN dish d ON d.fk_user = c.id_chef WHERE d.fk_category IN"+ getCategories(fk_cat) +" AND d.deleted = false AND d.status = true AND c.fk_neighborhood IN"+ getNeighborhoods(fk_neigh);
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    @Override
    public Optional<Chef> findChefById(int id) {
        final List<Chef> list = jdbcTemplate.query("SELECT * from  chef c INNER JOIN users s on c.id_chef = s.id_user WHERE c.id_chef = ?", new Object[] { id }, ROW_MAPPER);

        return list.stream().findFirst();
    }

    private String getNeighborhoods(int[] fkNeighborhood) {
        StringBuilder neighborhoods = new StringBuilder("(");
        for (int i = 0; i < fkNeighborhood.length; i++) {
            neighborhoods.append(fkNeighborhood[i]);
            if (i < fkNeighborhood.length - 1) {
                neighborhoods.append(", ");
            }
        }
        neighborhoods.append(")");

        return neighborhoods.toString();
    }

    private String getCategories(int[] fkCategories) {
        StringBuilder categories = new StringBuilder("(");
        for (int i = 0; i < fkCategories.length; i++) {
            categories.append(fkCategories[i]);
            if (i < fkCategories.length - 1) {
                categories.append(", ");
            }
        }
        categories.append(")");

        return categories.toString();
    }
}
