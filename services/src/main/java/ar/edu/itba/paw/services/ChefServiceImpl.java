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
import org.springframework.transaction.annotation.Transactional;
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
    @Transactional(readOnly = false)
    @Override
    public void registerChef(int id_user, int fk_neighborhood, String address, MultipartFile image, String description) throws IOException {
        LOGGER.atDebug().setMessage("Register as chef user with ID: {}").addArgument(id_user).log();
        int fkImg = imageService.uploadImage(image);
        chefDao.registerChef(id_user,fk_neighborhood,address,fkImg,description);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Chef> getChefs(int[] fkCat, int[] fkNeigh) {
        LOGGER.atDebug().setMessage("Getting all chefs").log();
        if(fkCat == null && fkNeigh == null) {
            return chefDao.getChefs();
        }else if(fkCat!=null && fkNeigh == null){
            return chefDao.getChefsByCategory(fkCat);
        }else if(fkCat == null){
            return chefDao.getChefsByNeighborhood(fkNeigh);
        }
        return chefDao.getChefsByCategoryAndNeighborhood(fkCat,fkNeigh);
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<Chef> findChefById(int id) {
        LOGGER.atDebug().setMessage("Getting chef with ID: {}").addArgument(id).log();
        return chefDao.findChefById(id);
    }


}
