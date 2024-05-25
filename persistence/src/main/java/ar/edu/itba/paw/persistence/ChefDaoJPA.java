package ar.edu.itba.paw.persistence;//package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ChefDao;
import ar.edu.itba.paw.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.sql.DataSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ChefDaoJPA implements ChefDao {

    @PersistenceContext
    private EntityManager em;
    @Override
    public Chef registerChef(User user, Neighborhood neighborhood, String address, int fkImage, String description) {
        Chef chef = new Chef(user,neighborhood,address,fkImage,description);
        em.persist(chef);
        return chef;
    }

    @Override
    public List<Chef> getChefs(){
        TypedQuery<Chef> query = em.createQuery("FROM Chef c", Chef.class);
        return query.getResultList();
    }

    private List<Chef> getChefsById(List<Integer> ids){
        TypedQuery<Chef> query = em.createQuery("FROM Dish d WHERE d.dishId in :list", Chef.class);
        query.setParameter("list",ids);
        return query.getResultList();
    }
    @Override
    public List<Chef> getChefsByCategory(Category[] cat) {
        return getChefs();
//        TypedQuery<Chef> query = em.createQuery("FROM Chef c WHERE c.categoryList in :list", Chef.class);
//        query.setParameter("list",cat);
//        return query.getResultList();
    }

    @Override
    public List<Chef> getChefsByNeighborhood(Neighborhood[] neigh) {
        TypedQuery<Chef> query = em.createQuery("FROM Chef c WHERE c.neighborhood in :list", Chef.class);
        query.setParameter("list",neigh);
        return query.getResultList();
    }

    @Override
    public List<Chef> getChefsByCategoryAndNeighborhood(Category[] cat, Neighborhood[] neigh) {
        return getChefs();
//        TypedQuery<Chef> query = em.createQuery("FROM Chef c WHERE c.categoryList in :list and c.neighborhood in :list2", Chef.class);
//        query.setParameter("list",cat);
//        query.setParameter("list2",neigh);
//        return query.getResultList();
    }

    @Override
    public Optional<Chef> findChefById(int id) {
        return Optional.ofNullable(em.find(Chef.class, id));
    }

//    private String arrayToFormatString(int[] array) {
//        StringBuilder string = new StringBuilder("(");
//        for (int i = 0; i < array.length; i++) {
//            string.append(array[i]);
//            if (i < array.length - 1) {
//                string.append(", ");
//            }
//        }
//        string.append(")");
//
//        return string.toString();
//    }

}
