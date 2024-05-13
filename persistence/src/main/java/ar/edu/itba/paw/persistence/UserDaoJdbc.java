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
//import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

@Repository
public class UserDaoJdbc implements UserDao {
    private static final RowMapper<User> ROW_MAPPER = (rs, rowNum) -> new User(
            rs.getInt("id_user"),
            rs.getString("first_name"),
            rs.getString("last_name"),
            rs.getString("email"),
            rs.getInt("phone_number"),
            rs.getString("password"),
            rs.getBoolean("is_chef")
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
    public Optional<User> findById(int id) {
        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE id_user = ?", new Object[] { id }, ROW_MAPPER);

        return list.stream().findFirst();
    }
//    @Override
//    public User login(String mail, String password){
//        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE email = ' "+mail+" ' and password = ' "+password+"'",  ROW_MAPPER);
//        if (!list.isEmpty()) {
//            return list.get(0);
//        } else {
//            return null;
//        }
//    }

    @Override
    public Optional<User> findByMail(String mail){
        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE email = ? ", new Object[] { mail }, ROW_MAPPER);
        return list.stream().findFirst();
    }




    private void createUser(String firstName, String lastName, String email, String password, String phone) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        // Hay q capturar cdo el mail esta repetido
        try {
            jdbcTemplate.update(new PreparedStatementCreator() {
                @Override
                public PreparedStatement createPreparedStatement(Connection con) throws SQLException {
                    PreparedStatement ps = con.prepareStatement("INSERT INTO users ( first_name, last_name, email, phone_number, password) VALUES ( ?, ?, ?, ?, ?)");
                    ps.setString(1, firstName);
                    ps.setString(2, lastName);
                    ps.setString(3, email);
                    ps.setInt(4, Integer.parseInt(phone));
                    ps.setString(5, password);
                    return ps;
                }
            }, keyHolder);
        }catch(Exception e){
            throw new RuntimeException();
        }
    }

    @Override
    public void register(String firstName, String lastName, String email, String password, String phone) {
        createUser(firstName, lastName, email, password, phone);
    }
    @Override
    public boolean mailAvailable(final String mail){
        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE email = ?", new Object[] { mail }, ROW_MAPPER);
        return list.isEmpty();
    }

    @Override
    public void changePassword(String email, String password) {

        jdbcTemplate.update("UPDATE users SET password = ? WHERE email = ?", password, email);
    }

    @Override
    public void setIsChef(int idUser) {
        jdbcTemplate.update("UPDATE users SET is_chef = true WHERE id_user = ?", idUser);
    }

    @Override
    public String getUserName(int idUser) {
        String sql = "SELECT CONCAT(first_name, ' ', last_name) AS full_name FROM users WHERE id_user = ?";
        return jdbcTemplate.queryForObject(sql, String.class, idUser);
    }

}
