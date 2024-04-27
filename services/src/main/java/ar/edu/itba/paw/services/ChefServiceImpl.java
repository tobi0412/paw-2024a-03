package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ChefDao;
import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ChefServiceImpl implements ChefService {

    private final ChefDao chefDao;
    @Autowired
    public ChefServiceImpl(ChefDao chefDao) {
        this.chefDao = chefDao;
    }

    @Override
    public void registerChef(int id_user, int fk_neighborhood, String address, int fk_image, String description) {
        chefDao.registerChef(id_user,fk_neighborhood,address,fk_image,description);
    }

    @Override
    public List<Chef> getChefs() { return chefDao.getChefs(); }

    @Override
    public List<Chef> getChefsByCategory(int[] fk_cat) {
        return chefDao.getChefsByCategory(fk_cat);
    }

    @Override
    public List<Chef> getChefsByNeighborhood(int[] fk_neigh) {
        return chefDao.getChefsByNeighborhood(fk_neigh);
    }

    @Override
    public List<Chef> getChefsByCategoryAndNeighborhood(int[] fk_cat, int[] fk_neigh) {
        return chefDao.getChefsByCategoryAndNeighborhood(fk_cat,fk_neigh);
    }

    @Override
    public Optional<Chef> findChefById(int id) {
        return chefDao.findChefById(id);
    }


}
