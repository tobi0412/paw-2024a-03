package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Dish;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.interfaces.UserDao;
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
public class UserDaoJdbc implements UserDao {
    private static final RowMapper<User> ROW_MAPPER = (rs, rowNum) -> new User(
            rs.getInt("dni"),
            rs.getString("first_name"),
            rs.getString("last_name"),
            rs.getString("email"),
            rs.getInt("phone_number"),
            rs.getString("address"),
            rs.getInt("fk_neighborhood")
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
    public Optional<User> findByUsername(String username){
        return Optional.empty();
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
            userData.put("fk_neighborhood", fkNeighborhood);

            try {

                simpleJdbcInsert.execute(userData);
                return new User(dni,email,phone_number,fkNeighborhood);
            } catch (Exception e) {
               //TODO: preguntar esto
                jdbcTemplate.update("UPDATE users SET email = ?, phone_number = ?, fk_neighborhood = ? WHERE dni = ?",new Object[] { email, phone_number, fkNeighborhood, dni });

                return new User(dni,email,phone_number,fkNeighborhood);
            }



        }


    public User login(String mail, String password){

        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE email = ? and password = ?", new Object[] { mail,password }, ROW_MAPPER);
        if (!list.isEmpty()) {
            return list.getFirst();
        } else {
            return null;
        }
    }


    private void createUser(String first_name, String last_name, String email, String password, String phone) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        // Hay q capturar cdo el mail esta repetido
        jdbcTemplate.update(new PreparedStatementCreator() {
            @Override
            public PreparedStatement createPreparedStatement(Connection con) throws SQLException {
                PreparedStatement ps = con.prepareStatement("INSERT INTO users (dni, first_name, last_name, email, phone_number, password) VALUES (?, ?, ?, ?, ?, ?)");
                ps.setInt(1, 1);
                ps.setString(2, first_name);
                ps.setString(3, last_name);
                ps.setString(4, email);
                ps.setInt(5, Integer.parseInt(phone));
                ps.setString(6, password);
                return ps;
            }
        }, keyHolder);
    }

    @Override
    public User register(String first_name, String last_name, String email, String password, String phone) {
//        Map<String, Object> userData = new HashMap<>();
//        userData.put("first_name", first_name);
//        userData.put("last_name", last_name);
//        userData.put("email", email);
//        userData.put("password", password);
//        userData.put("phone_number", phone);
//        userData.put("dni",1);
//        simpleJdbcInsert.execute(userData);
        createUser(first_name, last_name, email, password, phone);
        return login(email, password);
//        try {
//
//
//        }catch (Exception e){
//            // avisar q hubo error
//        }
//        return null;
    }
}
