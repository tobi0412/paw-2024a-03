package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.DishDao;
import ar.edu.itba.paw.interfaces.ImageDao;
import ar.edu.itba.paw.interfaces.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.io.File;
@Repository
public class FileManagerServiceImpl implements ImageService {

    private final ImageDao imageDao;

    @Autowired
    public FileManagerServiceImpl(ImageDao imageDao) {
        this.imageDao = imageDao;
    }
    @Override
    public int uploadImage(File image) {
        return imageDao.uploadImage(image);
    }

    @Override
    public File getImage(int fkImage) {
        return null;
    }
}
