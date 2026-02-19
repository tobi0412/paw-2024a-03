package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.CategoryDao;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoryDaoJPA implements CategoryDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Category> getCategories() {
        TypedQuery<Category> query = em.createQuery("from Category order by name asc", Category.class);
        return query.getResultList();
    }


    @Override
    public Optional<Category> getCategory(int id) {
        return Optional.ofNullable(em.find(Category.class, id));
    }

}
