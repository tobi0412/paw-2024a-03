package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Neighborhood;

import java.util.List;

public interface NeighborhoodDao {

    List<Neighborhood> getNeighborhoods();

    List<Neighborhood> getNeighborhoodsAndCant();
    List<Neighborhood> getNeighborhoodsAndCant(int user);
}
