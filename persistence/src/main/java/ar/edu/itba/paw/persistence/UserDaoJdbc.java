//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.models.Dish;
//import ar.edu.itba.paw.models.User;
//import ar.edu.itba.paw.interfaces.UserDao;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.jdbc.core.PreparedStatementCreator;
//import org.springframework.jdbc.core.RowMapper;
//import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
//import org.springframework.jdbc.support.GeneratedKeyHolder;
//import org.springframework.jdbc.support.KeyHolder;
//import org.springframework.stereotype.Repository;
////import org.springframework.transaction.annotation.Transactional;
//
//import javax.sql.DataSource;
//import java.sql.Connection;
//import java.sql.PreparedStatement;
//import java.sql.SQLException;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//import java.util.function.Supplier;
//
//@Repository
//public class UserDaoJdbc implements UserDao {
//    private static final RowMapper<User> ROW_MAPPER = (rs, rowNum) -> new User(
//            rs.getInt("id_user"),
//            rs.getString("first_name"),
//            rs.getString("last_name"),
//            rs.getString("email"),
//            rs.getInt("phone_number"),
//            rs.getString("password"),
//            rs.getBoolean("is_chef")
//    );
//
//
//    private final JdbcTemplate jdbcTemplate;
//    private final SimpleJdbcInsert simpleJdbcInsert;
//
//    @Autowired
//    public UserDaoJdbc(final DataSource ds) {
//        jdbcTemplate = new JdbcTemplate(ds);
//        simpleJdbcInsert = new SimpleJdbcInsert(ds)
//                .usingGeneratedKeyColumns("id_user")
//                .withTableName("users");
//    }
//
//    @Override
//    public Optional<User> findById(int id) {
//        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE id_user = ?", new Object[] { id }, ROW_MAPPER);
//
//        return list.stream().findFirst();
//    }
////    @Override
////    public User login(String mail, String password){
////        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE email = ' "+mail+" ' and password = ' "+password+"'",  ROW_MAPPER);
////        if (!list.isEmpty()) {
////            return list.get(0);
////        } else {
////            return null;
////        }
////    }
//
//    @Override
//    public Optional<User> findByMail(String mail){
//        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE email = ? ", new Object[] { mail }, ROW_MAPPER);
//        return list.stream().findFirst();
//    }
//
//    @Override
//    public User register(String firstName, String lastName, String email, String password, String phone) {
//        Map<String, Object> params = new HashMap<>();
//        params.put("first_name", firstName);
//        params.put("last_name", lastName);
//        params.put("email", email);
//        params.put("password", password);
//        params.put("phone_number", Integer.parseInt(phone));
//        params.put("is_chef", false);
//
//        Number id = simpleJdbcInsert.executeAndReturnKey(params);
//        return new User(id.intValue(), firstName, lastName, email, Integer.parseInt(phone), password, false);
//    }
//    @Override
//    public boolean mailAvailable(final String mail){
//        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE email = ?", new Object[] { mail }, ROW_MAPPER);
//        return list.isEmpty();
//    }
//
//    @Override
//    public void changePassword(String email, String password) {
//
//        jdbcTemplate.update("UPDATE users SET password = ? WHERE email = ?", password, email);
//    }
//
//    @Override
//    public void setIsChef(int idUser) {
//        jdbcTemplate.update("UPDATE users SET is_chef = true WHERE id_user = ?", idUser);
//    }
//
//    @Override
//    public String getUserName(int idUser) {
//        String sql = "SELECT CONCAT(first_name, ' ', last_name) AS full_name FROM users WHERE id_user = ?";
//        return jdbcTemplate.queryForObject(sql, String.class, idUser);
//    }
//
//}
