package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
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
    private final NeighborhoodService neighborhoodService;
    private final CategoryService categoryService;

    private final static Logger LOGGER = LoggerFactory.getLogger(ChefServiceImpl.class);

    @Autowired
    public ChefServiceImpl(ChefDao chefDao, ImageService imageService,NeighborhoodService neighborhoodService,CategoryService categoryService) {
        this.chefDao = chefDao;
        this.imageService=imageService;
        this.neighborhoodService=neighborhoodService;
        this.categoryService=categoryService;
    }
    @Transactional(readOnly = false)
    @Override
    public void registerChef(User user, Neighborhood neighborhood, String address, MultipartFile image, String description) throws IOException {
        LOGGER.atDebug().setMessage("Register as chef user with ID: {}").addArgument(user.getId()).log();
        int fkImg = imageService.uploadImage(image);
        chefDao.registerChef(user,neighborhood,address,fkImg,description);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Chef> searchChefsByName(String text){
        String escapedText = text.replace("/", "\\/").replace("%", "\\%");
        return chefDao.searchChefsByName(escapedText);
    }
    @Transactional (readOnly = true)
    @Override
    public List<Chef> getChefs(int[] icategories, int[] ineighborhoods, User current, int page) {
        LOGGER.atDebug().setMessage("Getting all chefs").log();
//        Category[] categories = null;
//        if(icategories != null) {
//            categories= new Category[icategories.length];
//            for (int i = 0; i < icategories.length; i++) {
//                categories[i] = categoryService.getCategory(icategories[i]).orElse(null);
//            }
//        }
//        Neighborhood [] neighborhoods = null;
//        if(ineighborhoods != null) {
//            neighborhoods = new Neighborhood[ineighborhoods.length];
//            for (int i = 0; i < ineighborhoods.length; i++) {
//                neighborhoods[i] = neighborhoodService.getNeighborhood(ineighborhoods[i]).orElse(null);
//            }
//        }

//        if(categories == null && neighborhoods == null) {
//            return chefDao.getChefs(current,page);
//        }else if(categories!=null && neighborhoods == null){
//            return chefDao.getChefsByCategory(categories,current,page);
//        }else if(categories == null){
//            return chefDao.getChefsByNeighborhood(neighborhoods,current,page);
//        }
//        return chefDao.getChefsByCategoryAndNeighborhood(categories,neighborhoods,current,page);
        if(icategories == null && ineighborhoods == null) {
            return chefDao.getChefs(current,page);
        }else if(icategories!=null && ineighborhoods == null){
            return chefDao.getChefsByCategory(icategories,current,page);
        }else if(icategories == null){
            return chefDao.getChefsByNeighborhood(ineighborhoods,current,page);
        }
        return chefDao.getChefsByCategoryAndNeighborhood(icategories,ineighborhoods,current,page);
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<Chef> findChefById(int id) {
        LOGGER.atDebug().setMessage("Getting chef with ID: {}").addArgument(id).log();
        return chefDao.findChefById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(int[] category, int [] neighborhood, int currentPage,User user){
        return !getChefs(category,neighborhood,user,currentPage+1).isEmpty();
    }

    @Transactional(readOnly = true)
    @Override
    public List<Chef> getTopChefs(int cant){
        return chefDao.getTopChefs(cant);
    }

    @Transactional(readOnly = false)
    @Override
    public Chef editChef(int id, String firstName, String lastName, String phone, String address, String description, int neighborhood, MultipartFile image) throws IOException {
        if(image.isEmpty()){
            return chefDao.editChef(id,firstName,lastName,phone,address,description,neighborhoodService.getNeighborhood(neighborhood).orElse(null),-1);
        }else{
            int fkImage = imageService.uploadImage(image);
            return chefDao.editChef(id,firstName,lastName,phone,address,description,neighborhoodService.getNeighborhood(neighborhood).orElse(null),fkImage);
        }
    }
}
