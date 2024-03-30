package ar.edu.itba.paw.persistence;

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
    private static final RowMapper<User> ROW_MAPPER = (rs, rowNum) -> new User(rs.getLong("userid"), rs.getString("username"));

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    @Autowired
    public UserDaoJdbc(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(ds)
                .usingGeneratedKeyColumns("userid")
                        .withTableName("users");
    }

    @Override
    public Optional<User> findById(long id) {
        final List<User> list = jdbcTemplate.query("SELECT * from users WHERE userid = ?", new Object[] { id }, ROW_MAPPER);

        return list.stream().findFirst();
    }


        @Override
        public User create(final String username) {
            Map<String, Object> userData = new HashMap<>();
            userData.put("username", username);

            final Number generatedId = simpleJdbcInsert.executeAndReturnKey(userData);

            return new User(generatedId.longValue(), username);

        }
}
