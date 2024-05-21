package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;

import java.util.List;

public interface NeighborhoodService {

    List<Neighborhood> getNeighborhoods();

    List<Neighborhood> getNeighborhoodsAndCant(User user);
}
