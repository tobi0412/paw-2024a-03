package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.NeighborhoodDao;
import ar.edu.itba.paw.models.Category;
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
    public List<Neighborhood> getNeighborhoodsAndCant() {
        String sql = "select id_neighborhood,n.name, count(*) as cant from neighborhood n INNER JOIN chef c on c.fk_neighborhood = n.id_neighborhood inner join users u on u.id_user = c.id_chef  inner join dish d on d.fk_user = u.id_user where d.status = true AND d.deleted = false group by id_neighborhood order by name asc";

        List<Object[]> results = em.createNativeQuery(sql).getResultList();
        List<Neighborhood> neighborhoods = new ArrayList<>();

        for(Object[] result : results) {
            int idNeigh = ((Number) result[0]).intValue();
            String name = (String) result[1];
            int cant = ((Number) result[2]).intValue();
            Neighborhood nei = new Neighborhood(name, cant);
            nei.setIdNeighborhood(idNeigh);
            neighborhoods.add(nei);
        }

        return neighborhoods;
    }
    @Override
    public List<Neighborhood> getNeighborhoodsAndCant(User user) {

        String sql = "select id_neighborhood,n.name, count(*) as cant from neighborhood n INNER JOIN chef c on c.fk_neighborhood = n.id_neighborhood inner join users u on u.id_user = c.id_chef  inner join dish d on d.fk_user = u.id_user where d.status = true AND d.fk_user <> ?1 AND d.deleted = false group by id_neighborhood order by name asc";

        List<Object[]> results = em.createNativeQuery(sql)
                .setParameter(1,user.getId())
                .getResultList();
        List<Neighborhood> neighborhoods = new ArrayList<>();

        for(Object[] result : results) {
            int idNeigh = ((Number) result[0]).intValue();
            String name = (String) result[1];
            int cant = ((Number) result[2]).intValue();
            Neighborhood nei = new Neighborhood(name, cant);
            nei.setIdNeighborhood(idNeigh);
            neighborhoods.add(nei);
        }

        return neighborhoods;
    }


    @Override
    public List<Neighborhood> getNeighborhoodsAndCantChef() {
        String sql = "SELECT n.id_neighborhood, n.name, COUNT(DISTINCT ch.id_chef) AS cant FROM neighborhood n INNER JOIN chef ch ON n.id_neighborhood = ch.fk_neighborhood INNER JOIN dish d ON d.fk_user = ch.id_chef WHERE d.status = true AND d.deleted = false AND d.stock > 0 GROUP BY n.id_neighborhood, n.name ORDER BY n.name ASC";

        List<Object[]> results = em.createNativeQuery(sql).getResultList();
        List<Neighborhood> neighborhoods = new ArrayList<>();

        for(Object[] result : results) {
            int idNeigh = ((Number) result[0]).intValue();
            String name = (String) result[1];
            int cant = ((Number) result[2]).intValue();
            Neighborhood nei = new Neighborhood(name, cant);
            nei.setIdNeighborhood(idNeigh);
            neighborhoods.add(nei);
        }

        return neighborhoods;
    }
    @Override
    public List<Neighborhood> getNeighborhoodsAndCantChef(User user) {

        String sql = "SELECT n.id_neighborhood, n.name, COUNT(DISTINCT ch.id_chef) AS cant FROM neighborhood n INNER JOIN chef ch ON n.id_neighborhood = ch.fk_neighborhood INNER JOIN dish d ON d.fk_user = ch.id_chef WHERE d.status = true AND d.deleted = false AND d.fk_user <> ?1 AND d.stock > 0 GROUP BY n.id_neighborhood, n.name ORDER BY n.name ASC";

        List<Object[]> results = em.createNativeQuery(sql)
                .setParameter(1,user.getId())
                .getResultList();
        List<Neighborhood> neighborhoods = new ArrayList<>();

        for(Object[] result : results) {
            int idNeigh = ((Number) result[0]).intValue();
            String name = (String) result[1];
            int cant = ((Number) result[2]).intValue();
            Neighborhood nei = new Neighborhood(name, cant);
            nei.setIdNeighborhood(idNeigh);
            neighborhoods.add(nei);
        }

        return neighborhoods;
    }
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
