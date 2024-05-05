package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.NeighborhoodDao;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.models.Neighborhood;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NeighborhoodServiceImpl implements NeighborhoodService {

    private final NeighborhoodDao neighborhoodDao;

    @Autowired
    public NeighborhoodServiceImpl(NeighborhoodDao neighborhoodDao){
        this.neighborhoodDao = neighborhoodDao;
    }

    @Override
    public List<Neighborhood> getNeighborhoods(){
        return neighborhoodDao.getNeighborhoods();
    }

    @Override
    public List<Neighborhood> getNeighborhoodsAndCant(int user) {
        return neighborhoodDao.getNeighborhoodsAndCant(user);
    }
}
