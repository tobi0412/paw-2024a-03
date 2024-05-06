package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Neighborhood;

import java.util.List;

public interface NeighborhoodService {

    List<Neighborhood> getNeighborhoods();
    List<Neighborhood> getNeighborhoodsAndCant();
    List<Neighborhood> getNeighborhoodsAndCant(int user);
}
