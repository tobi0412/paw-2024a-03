package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class ChefServiceImpl implements ChefService {

    private final ChefDao chefDao;
    private final ImageService imageService;

    private final static Logger LOGGER = LoggerFactory.getLogger(ChefServiceImpl.class);

    @Autowired
    public ChefServiceImpl(ChefDao chefDao, ImageService imageService) {
        this.chefDao = chefDao;
        this.imageService=imageService;
    }

    @Override
    public void registerChef(int id_user, int fk_neighborhood, String address, MultipartFile image, String description) throws IOException {
        LOGGER.atDebug().setMessage("Register as chef user with ID: {}").addArgument(id_user).log();
        int fkImg = imageService.uploadImage(image);
        chefDao.registerChef(id_user,fk_neighborhood,address,fkImg,description);
    }

    @Override
    public List<Chef> getChefs() {
        LOGGER.atDebug().setMessage("Getting all chefs").log();
        return chefDao.getChefs();
    }

    @Override
    public List<Chef> getChefsByCategory(int[] fk_cat) {
        LOGGER.atDebug().setMessage("Getting chefs with categories {}").addArgument(fk_cat).log();
        return chefDao.getChefsByCategory(fk_cat);
    }

    @Override
    public List<Chef> getChefsByNeighborhood(int[] fk_neigh) {
        LOGGER.atDebug().setMessage("Getting chefs with neighborhoods {}").addArgument(fk_neigh).log();
        return chefDao.getChefsByNeighborhood(fk_neigh);
    }

    @Override
    public List<Chef> getChefsByCategoryAndNeighborhood(int[] fk_cat, int[] fk_neigh) {
        LOGGER.atDebug().setMessage("Getting chefs with neighborhoods {} and categories {}")
                .addArgument(fk_neigh)
                .addArgument(fk_cat)
                .log();
        return chefDao.getChefsByCategoryAndNeighborhood(fk_cat,fk_neigh);
    }

    @Override
    public Optional<Chef> findChefById(int id) {
        LOGGER.atDebug().setMessage("Getting chef with ID: {}").addArgument(id).log();
        return chefDao.findChefById(id);
    }


}
