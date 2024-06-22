package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.CategoryDao;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoryDaoJPA implements CategoryDao {

    @PersistenceContext
    private EntityManager em;

    // las queries que son con cant usamos nativeQuery

    @Override
    public List<Category> getCategoriesAndCant() {
        String sql = "SELECT c.id_category, c.name, COUNT(*) as cant " +
                "FROM category c " +
                "INNER JOIN dish d ON c.id_category = d.fk_category " +
                "WHERE d.status = true AND d.deleted = false " +
                "GROUP BY c.id_category, c.name " +
                "ORDER BY c.name ASC";

        List<Object[]> results = em.createNativeQuery(sql).getResultList();
        List<Category> categories = new ArrayList<>();

        for(Object[] result : results) {
            int idCategory = ((Number) result[0]).intValue();
            String name = (String) result[1];
            int cant = ((Number) result[2]).intValue();
            Category cat = new Category(name, cant);
            cat.setIdCategory(idCategory);
            categories.add(cat);
        }

        return categories;
    }

    @Override
    public List<Category> getCategoriesAndCantChef() {
        String sql = "SELECT c.id_category, c.name, COUNT(DISTINCT ch.id_chef) AS cant FROM category c INNER JOIN dish d ON c.id_category = d.fk_category INNER JOIN chef ch ON d.fk_user = ch.id_chef WHERE d.status = true AND d.deleted = false GROUP BY c.id_category, c.name ORDER BY c.name ASC";

        List<Object[]> results = em.createNativeQuery(sql).getResultList();
        List<Category> categories = new ArrayList<>();

        for(Object[] result : results) {
            int idCategory = ((Number) result[0]).intValue();
            String name = (String) result[1];
            int cant = ((Number) result[2]).intValue();
            Category cat = new Category(name, cant);
            cat.setIdCategory(idCategory);
            categories.add(cat);
        }

        return categories;
    }

    @Override
    public List<Category> getCategoriesAndCantChef(User user) {
        String sql = "SELECT c.id_category, c.name, COUNT(DISTINCT ch.id_chef) AS cant FROM category c INNER JOIN dish d ON c.id_category = d.fk_category INNER JOIN chef ch ON d.fk_user = ch.id_chef WHERE d.status = true AND d.fk_user <> ?1 AND d.deleted = false AND d.stock > 0 GROUP BY c.id_category, c.name ORDER BY c.name ASC";

        List<Object[]> results = em.createNativeQuery(sql).setParameter(1, user.getId()).getResultList();
        List<Category> categories = new ArrayList<>();

        for(Object[] result : results) {
            int idCategory = ((Number) result[0]).intValue();
            String name = (String) result[1];
            int cant = ((Number) result[2]).intValue();
            Category cat = new Category(name, cant);
            cat.setIdCategory(idCategory);
            categories.add(cat);
        }

        return categories;
    }

    @Override
    public List<Category> getCategoriesAndCant(User user) {
        String sql = "SELECT c.id_category, c.name, COUNT(*) as cant " +
                "FROM category c " +
                "INNER JOIN dish d ON c.id_category = d.fk_category " +
                "WHERE d.status = true AND d.fk_user <> ?1 AND d.deleted = false " +
                "GROUP BY c.id_category, c.name " +
                "ORDER BY c.name ASC";

        List<Object[]> results = em.createNativeQuery(sql)
                .setParameter(1, user.getId())
                .getResultList();
        List<Category> categories = new ArrayList<>();

        for(Object[] result : results) {
            int idCategory = ((Number) result[0]).intValue();
            String name = (String) result[1];
            int cant = ((Number) result[2]).intValue();
            Category cat = new Category(name, cant);
            cat.setIdCategory(idCategory);
            categories.add(cat);
        }

        return categories;
    }


    @Override
    public List<Category> getCategories() {
        TypedQuery<Category> query = em.createQuery("from Category order by name asc", Category.class);
        return query.getResultList();
    }

    @Override
    public List<Category> getCategoriesAndCantFromChef(Chef chef) {
        String sql = "SELECT c.id_category, c.name, COUNT(*) as cant " +
                "FROM category c " +
                "INNER JOIN dish d ON c.id_category = d.fk_category " +
                "WHERE d.status = true AND d.deleted = false AND d.stock > 0 AND d.fk_user = ?1 " +
                "GROUP BY c.id_category, c.name " +
                "ORDER BY c.name ASC";

        List<Object[]> results = em.createNativeQuery(sql)
                .setParameter(1, chef.getId())
                .getResultList();
        List<Category> categories = new ArrayList<>();

        for(Object[] result : results) {
            int idCategory = ((Number) result[0]).intValue();
            String name = (String) result[1];
            int cant = ((Number) result[2]).intValue();
            Category cat = new Category(name, cant);
            cat.setIdCategory(idCategory);
            categories.add(cat);
        }

        return categories;
    }


    @Override
    public List<Category> getCategoriesFromChef(Chef chef) {
        String sql = "SELECT DISTINCT c.id_category, c.name FROM Category c JOIN Dish d ON c.id_category = d.fk_category WHERE d.status = true AND d.deleted = false AND d.fk_user = ?1";
        List<Object[]> results = em.createNativeQuery(sql)
                .setParameter(1, chef.getId())
                .getResultList();

        List<Category> categories = new ArrayList<>();

        for(Object[] result : results) {
//            int idCategory = ((Number) result[0]).intValue();
            String name = (String) result[1];
            Category cat = new Category(name);
//            cat.setIdCategory(idCategory);
            categories.add(cat);
        }
        return categories;
    }

    @Override
    public Optional<Category> getCategory(int id) {
        return Optional.ofNullable(em.find(Category.class, id));
    }

}
