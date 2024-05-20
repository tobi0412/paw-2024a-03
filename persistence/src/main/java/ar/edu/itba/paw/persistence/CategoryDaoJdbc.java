//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.interfaces.CategoryDao;
//import ar.edu.itba.paw.models.Category;
//import ar.edu.itba.paw.models.Dish;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.jdbc.core.RowMapper;
//import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
//import org.springframework.stereotype.Repository;
//
//import javax.sql.DataSource;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@Repository
//public class CategoryDaoJdbc implements CategoryDao {
//
//    private static final RowMapper<Category> ROW_MAPPER = (rs, rowNum) -> new Category(
//            rs.getInt("id_category"),
//            rs.getString("name"),
//            0
//    );
//
//    private static final RowMapper<Category> ROW_MAPPER_WITH_CANT = (rs, rowNum) -> new Category(
//            rs.getInt("id_category"),
//            rs.getString("name"),
//            rs.getInt("cant")
//    );
//
//
//    private final JdbcTemplate jdbcTemplate;
//
//    private final SimpleJdbcInsert simpleJdbcInsert;
//
//    @Autowired
//    public CategoryDaoJdbc(final DataSource ds) {
//        jdbcTemplate = new JdbcTemplate(ds);
//        simpleJdbcInsert = new SimpleJdbcInsert(ds)
//                .usingGeneratedKeyColumns("id_category")
//                .withTableName("category");
//    }
//
//    @Override
//    public List<Category> getCategoriesAndCant() {
//        final List<Category> list = jdbcTemplate.query("select id_category,c.name,count(*) as cant from category c inner join dish d on c.id_category = d.fk_category where status = true group by id_category order by name asc", ROW_MAPPER_WITH_CANT);
//        return list;
//    }
//
//    @Override
//    public List<Category> getCategoriesAndCant(int user) {
//        final List<Category> list = jdbcTemplate.query("select id_category,c.name,count(*) as cant from category c inner join dish d on c.id_category = d.fk_category where status = true "+ "AND d.fk_user !=" + user + " group by id_category order by name asc", ROW_MAPPER_WITH_CANT);
//        return list;
//    }
//
//    @Override
//    public List<Category> getCategories() {
//        final List<Category> list = jdbcTemplate.query("select * from category order by name asc", ROW_MAPPER);
//        return list;
//    }
//
//    @Override
//    public List<Category> getCategoriesAndCantFromChef(int fkChef){
//        final List<Category> list = jdbcTemplate.query("select id_category,c.name,count(*) as cant from category c inner join dish d on c.id_category = d.fk_category where status = true and deleted = false and d.fk_user = "+fkChef+" group by id_category order by name asc" , ROW_MAPPER_WITH_CANT);
//        return list;
//    }
//
//    @Override
//    public List<Category> getCategoriesFromChef (int fkChef){
//        final List<Category> list = jdbcTemplate.query("SELECT DISTINCT c.name, c.id_category FROM category c inner join dish u ON u.fk_category = c.id_category WHERE u.fk_user = "+fkChef , ROW_MAPPER);
//        return list;
//    }
//}
