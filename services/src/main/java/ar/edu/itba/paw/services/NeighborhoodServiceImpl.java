package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.NeighborhoodDao;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.models.Neighborhood;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NeighborhoodServiceImpl implements NeighborhoodService {

    private final NeighborhoodDao neighborhoodDao;

    private final static Logger LOGGER = LoggerFactory.getLogger(NeighborhoodServiceImpl.class);


    @Autowired
    public NeighborhoodServiceImpl(NeighborhoodDao neighborhoodDao){
        this.neighborhoodDao = neighborhoodDao;
    }

    @Override
    public List<Neighborhood> getNeighborhoods(){
        LOGGER.atDebug().setMessage("Getting neighborhoods").log();

        return neighborhoodDao.getNeighborhoods();
    }

    @Override
    public List<Neighborhood> getNeighborhoodsAndCant() {
        LOGGER.atDebug().setMessage("Getting neighborhoods and Quantity").log();

        return neighborhoodDao.getNeighborhoodsAndCant();
    }
    @Override
    public List<Neighborhood> getNeighborhoodsAndCant(int user) {
        LOGGER.atDebug().setMessage("Getting neighborhoods and Quantity for user: {}").addArgument(user).log();

        return neighborhoodDao.getNeighborhoodsAndCant(user);
    }
}
