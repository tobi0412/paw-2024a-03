package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import java.util.List;
import java.util.Optional;

public interface NeighborhoodDao {

    List<Neighborhood> getNeighborhoods();

    List<Neighborhood> getNeighborhoodsAndCant();

    List<Neighborhood> getNeighborhoodsAndCant(User user);

    List<Neighborhood> getNeighborhoodsAndCantChef();

    List<Neighborhood> getNeighborhoodsAndCantChef(User user);

    Optional<Neighborhood> getNeighborhood(int id);
}
