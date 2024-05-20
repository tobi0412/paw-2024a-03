//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.interfaces.NeighborhoodDao;
//import ar.edu.itba.paw.models.Category;
//import ar.edu.itba.paw.models.Neighborhood;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.jdbc.core.RowMapper;
//import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
//import org.springframework.stereotype.Repository;
//
//import javax.persistence.EntityManager;
//import javax.persistence.PersistenceContext;
//import javax.persistence.TypedQuery;
//import javax.sql.DataSource;
//import java.util.List;
//
//@Repository
//public class NeighborhoodDaoJPA implements NeighborhoodDao {
//
//    @PersistenceContext
//    private EntityManager em;
//
//    @Override
//    public List<Neighborhood> getNeighborhoodsAndCant() {
//
//
//        TypedQuery<Neighborhood> query = em.createQuery(jpql, Neighborhood.class);
//        return query.getResultList();
//    }
//    @Override
//    public List<Neighborhood> getNeighborhoodsAndCant(int user) {
//        final List<Neighborhood> list = jdbcTemplate.query("select id_neighborhood,n.name, count(*) as cant from neighborhood n INNER JOIN chef c on c.fk_neighborhood = n.id_neighborhood inner join users u on u.id_user = c.id_chef  inner join dish d on d.fk_user = u.id_user  where d.status = true AND d.deleted = false "+ "AND d.fk_user !=" + user + " group by id_neighborhood order by name asc", ROW_MAPPER_WITH_CANT);
//        return list;
//    }
//
//    @Override
//    public List<Neighborhood> getNeighborhoods() {
//        final List<Neighborhood> list = jdbcTemplate.query("select * from neighborhood order by name asc", ROW_MAPPER);
//        return list;
//    }
//}
