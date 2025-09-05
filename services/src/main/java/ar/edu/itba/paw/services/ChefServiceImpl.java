package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.*;
import ar.edu.itba.paw.models.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ChefServiceImpl implements ChefService {

    private final ChefDao chefDao;
    private final ImageService imageService;
    private final NeighborhoodService neighborhoodService;
    private final ReviewService reviewService;

    private final static Logger LOGGER = LoggerFactory.getLogger(ChefServiceImpl.class);

    @Autowired
    public ChefServiceImpl(ChefDao chefDao, ImageService imageService,NeighborhoodService neighborhoodService, ReviewService reviewService) {
        this.chefDao = chefDao;
        this.imageService=imageService;
        this.neighborhoodService=neighborhoodService;
        this.reviewService=reviewService;
    }

    @Transactional(readOnly = false)
    @Override
    public void registerChef(User user, Neighborhood neighborhood, String address, MultipartFile image, String description,boolean cash, boolean transfer, String cbu) throws IOException {
        LOGGER.atDebug().setMessage("Register as chef user with ID: {}").addArgument(user.getId()).log();
        int fkImg = imageService.uploadImage(image);
        chefDao.registerChef(user,neighborhood,address,fkImg,description,cash,transfer,cbu);
    }

    @Transactional (readOnly = true)
    @Override
    public List<Chef> searchChefsByName(String text){
        String escapedText = text.replace("/", "\\/").replace("%", "\\%");
        return chefDao.searchChefsByName(escapedText);
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<Chef> findChefById(int id) {
        LOGGER.atDebug().setMessage("Getting chef with ID: {}").addArgument(id).log();
        return chefDao.findChefById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean nextPage(int[] category, int [] neighborhood, int currentPage,User user, int orderBy, int minRating){
        return chefDao.nextPage(neighborhood,category,user,currentPage,orderBy,minRating);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Chef> getTopChefs(int cant){
        return chefDao.getTopChefs(cant);
    }

    @Transactional(readOnly = false)
    @Override
    public Chef editChef(int id, String firstName, String lastName, String phone, String address, String description, int neighborhood, MultipartFile image,boolean cash, boolean transfer, String cbu) throws IOException {
        if(image.isEmpty()){
            return chefDao.editChef(id,firstName,lastName,phone,address,description,neighborhoodService.getNeighborhood(neighborhood).orElse(null),-1,cash,transfer,cbu);
        }else{
            int fkImage = imageService.uploadImage(image);
            return chefDao.editChef(id,firstName,lastName,phone,address,description,neighborhoodService.getNeighborhood(neighborhood).orElse(null),fkImage,cash,transfer,cbu);
        }
    }
    @Transactional(readOnly = true)
    @Override
    public List<Chef> getChefs(int[] icategories, int[] ineighborhoods, User current, int page, int orderBy, int minRating) {
        return chefDao.queryBuilder(ineighborhoods,icategories,current,page, orderBy, minRating);
//        if(icategories == null && ineighborhoods == null) {
//            return chefDao.getChefs(current,page);
//        }else if(icategories!=null && ineighborhoods == null){
//            return chefDao.getChefsByCategory(icategories,current,page);
//        }else if(icategories == null){
//            return chefDao.getChefsByNeighborhood(ineighborhoods,current,page);
//        }
//        return chefDao.getChefsByCategoryAndNeighborhood(icategories,ineighborhoods,current,page);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Chef> getChefs(int[] icategories, int[] ineighborhoods, User current, int page, int size, int orderBy, int minRating) {
        return chefDao.queryBuilder(ineighborhoods,icategories,current,page, size, orderBy, minRating);
    }

    @Transactional(readOnly = true)
    @Override
    public long getTotalCount(int[] categories, int[] neighborhoods, User current, int minRating) {
        return chefDao.getTotalCount(neighborhoods, categories, current, minRating);
    }

    @Transactional(readOnly=false)
    @Override
    public void rateChef(Chef chef, int rating, String comment, User user) {
        chefDao.rateChef(chef, rating);
        LocalDateTime time = LocalDateTime.now();
        reviewService.create(rating, comment, chef, user, time);
    }

}
