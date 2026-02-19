package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.NeighborhoodDao;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class NeighborhoodDaoJPA implements NeighborhoodDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<Neighborhood> getNeighborhoods() {
        TypedQuery<Neighborhood> query = em.createQuery("from Neighborhood ORDER BY name asc", Neighborhood.class);
        return query.getResultList();
    }

    @Override
    public Optional<Neighborhood> getNeighborhood(int id) {
        return Optional.ofNullable(em.find(Neighborhood.class, id));
    }
}
