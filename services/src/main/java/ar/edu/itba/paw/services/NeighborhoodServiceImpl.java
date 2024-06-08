package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.NeighborhoodDao;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class NeighborhoodServiceImpl implements NeighborhoodService {

    private final NeighborhoodDao neighborhoodDao;

    private final static Logger LOGGER = LoggerFactory.getLogger(NeighborhoodServiceImpl.class);


    @Autowired
    public NeighborhoodServiceImpl(NeighborhoodDao neighborhoodDao){
        this.neighborhoodDao = neighborhoodDao;
    }

    @Transactional(readOnly = true)
    @Override
    public List<Neighborhood> getNeighborhoods(){
        LOGGER.atDebug().setMessage("Getting neighborhoods").log();

        return neighborhoodDao.getNeighborhoods();
    }


    @Transactional (readOnly = true)
    @Override
    public List<Neighborhood> getNeighborhoodsAndCant(User user) {
        LOGGER.atDebug().setMessage("Getting neighborhoods and Quantity for user: {}").addArgument(user).log();

        if(user == null){
            return neighborhoodDao.getNeighborhoodsAndCant();
        }

        return neighborhoodDao.getNeighborhoodsAndCant(user);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Neighborhood> getNeighborhoodsAndCantChef(User user) {
        LOGGER.atDebug().setMessage("Getting neighborhoods and Quantity for user: {}").addArgument(user).log();

        if(user == null){
            return neighborhoodDao.getNeighborhoodsAndCantChef();
        }

        return neighborhoodDao.getNeighborhoodsAndCantChef(user);
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<Neighborhood> getNeighborhood(int id){
        LOGGER.atDebug().setMessage("Getting neighborhood with id: {}").addArgument(id).log();

        return neighborhoodDao.getNeighborhood(id);
    }
}
