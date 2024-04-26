package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.NeighborhoodDao;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Neighborhood;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
public class NeighborhoodDaoJdbc implements NeighborhoodDao {

    private static final RowMapper<Neighborhood> ROW_MAPPER_WITH_CANT = (rs, rowNum) -> new Neighborhood(
            rs.getInt("id_neighborhood"),
            rs.getString("name"),
            rs.getInt("cant")
    );

    private static final RowMapper<Neighborhood> ROW_MAPPER= (rs, rowNum) -> new Neighborhood(
            rs.getInt("id_neighborhood"),
            rs.getString("name"),
        0
    );
    private final JdbcTemplate jdbcTemplate;

    private final SimpleJdbcInsert simpleJdbcInsert;

    @Autowired
    public NeighborhoodDaoJdbc(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(ds)
                .usingGeneratedKeyColumns("id_neighborhood")
                .withTableName("neighborhood");
    }

    @Override
    public List<Neighborhood> getNeighborhoodsAndCant() {
        final List<Neighborhood> list = jdbcTemplate.query("select id_neighborhood,n.name,count(*) as cant from neighborhood n inner join users u on n.id_neighborhood = u.fk_neighborhood inner join dish d on d.fk_user = u.id_user where status = true group by id_neighborhood order by name asc;", ROW_MAPPER_WITH_CANT);
        return list;
    }

    @Override
    public List<Neighborhood> getNeighborhoods() {
        final List<Neighborhood> list = jdbcTemplate.query("select * from neighborhood order by name asc", ROW_MAPPER);
        return list;
    }
}
