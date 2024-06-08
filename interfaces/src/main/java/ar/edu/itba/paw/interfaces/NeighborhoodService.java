package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Optional;

public interface NeighborhoodService {

    List<Neighborhood> getNeighborhoods();

    Optional<Neighborhood> getNeighborhood(int id);

    List<Neighborhood> getNeighborhoodsAndCant(User user);

    List<Neighborhood> getNeighborhoodsAndCantChef(User user);
}
