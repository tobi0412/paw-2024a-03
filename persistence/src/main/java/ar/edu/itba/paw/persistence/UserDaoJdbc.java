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
//import java.util.function.Supplier;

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

//    private static class UserDaoTransaction implements UserDao{
//        UserDao realDao;
//
//        private <T> T runAsTransaction (Supplier<T> sup){
//            jdbcTemplate.execute("BEGIN TRANSACTION ");
//            try{
//                return sup.get();
//            }catch (Exception e){
//                jdbcTemplate.execute("ROLLBACK ");
//            }finally {
//                jdbcTemplate.execute("COMMIT ");
//            }
//        }
//
//        @Override
//        public Optional<User> findById(int id) {
//            return runAsTransaction(()->realDao.findById(id));
//        }
//
//        @Override
//        public User login(String mail, String password) {
//            return null;
//        }
//
//        @Override
//        public User register(String first_name, String last_name, String email, String password, String phone) {
//            return null;
//        }
//
//        @Override
//        public boolean mailAvailable(String mail) {
//            return false;
//        }
//
//        @Override
//        public Optional<User> findByMail(String username) {
//            return Optional.empty();
//        }
//
//        @Override
//        public void changePassword(String email, String password) {
//
//        }
//
//        @Override
//        public void setIsChef(int id_user) {
//
//        }
//    }

    @Override
    public Optional<User> findById(int id) {
        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE id_user = ?", new Object[] { id }, ROW_MAPPER);

        return list.stream().findFirst();
    }
    @Override
    public User login(String mail, String password){
        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE email = ' "+mail+" ' and password = ' "+password+"'",  ROW_MAPPER);
        if (!list.isEmpty()) {
            return list.get(0);
        } else {
            return null;
        }
    }

    @Override
    public Optional<User> findByMail(String mail){
        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE email = ? ", new Object[] { mail }, ROW_MAPPER);
        return list.stream().findFirst();
    }




    private boolean createUser(String first_name, String last_name, String email, String password, String phone) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        // Hay q capturar cdo el mail esta repetido
        try {
            jdbcTemplate.update(new PreparedStatementCreator() {
                @Override
                public PreparedStatement createPreparedStatement(Connection con) throws SQLException {
                    PreparedStatement ps = con.prepareStatement("INSERT INTO users ( first_name, last_name, email, phone_number, password) VALUES ( ?, ?, ?, ?, ?)");
                    ps.setString(1, first_name);
                    ps.setString(2, last_name);
                    ps.setString(3, email);
                    ps.setInt(4, Integer.parseInt(phone));
                    ps.setString(5, password);
                    return ps;
                }
            }, keyHolder);
            return true;
        }catch(Exception e){
            return false;
        }
    }

    @Override
    public User register(String first_name, String last_name, String email, String password, String phone) {
        boolean b=createUser(first_name, last_name, email, password, phone);
        if (b) {
            return login(email, password);
        }else{
            return null;
        }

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
    public void setIsChef(int id_user) {
        jdbcTemplate.update("UPDATE users SET is_chef = true WHERE id_user = ?", id_user);
    }
//    @Override
//    public List<User> getChefs(){
//        return jdbcTemplate.query("SELECT * from users WHERE is_chef = true", ROW_MAPPER);
//    }
}
