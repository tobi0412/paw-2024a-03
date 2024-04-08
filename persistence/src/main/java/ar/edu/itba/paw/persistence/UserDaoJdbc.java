package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.interfaces.UserDao;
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
public class UserDaoJdbc implements UserDao {
    /*dni INTEGER,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255) UNIQUE,
    phone_number INTEGER,
    address VARCHAR(255),
    fkNeighborhood INTEGER,*/
    private static final RowMapper<User> ROW_MAPPER = (rs, rowNum) -> new User(
            rs.getInt("dni"),
            rs.getString("first_name"),
            rs.getString("last_name"),
            rs.getString("email"),
            rs.getInt("phone_number"),
            rs.getString("address"),
            rs.getInt("fkNeighborhood")
    );


    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    @Autowired
    public UserDaoJdbc(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(ds)
                        .withTableName("users");
    }

    @Override
    public Optional<User> findByDNI(int dni) {
        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE dni = ?", new Object[] { dni }, ROW_MAPPER);

        return list.stream().findFirst();
    }


        @Override
        public User create(final int dni, final String email, final int phone_number, final int fkNeighborhood) {
            Map<String, Object> userData = new HashMap<>();
            userData.put("dni", dni);
            userData.put("email", email);
            userData.put("phone_number", phone_number);
            userData.put("fkNeighborhood", fkNeighborhood);

            try {

                simpleJdbcInsert.execute(userData);
                return new User(dni,email,phone_number,fkNeighborhood);
            } catch (Exception e) {
               //TODO: preguntar esto
                jdbcTemplate.update("UPDATE user SET email = ?, phone_number = ?, fkNeighborhood = ? WHERE dni = ?",new Object[] { email, phone_number, fkNeighborhood, dni });

                return new User(dni,email,phone_number,fkNeighborhood);
            }



        }

}
