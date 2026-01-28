package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.ImageDao;
import ar.edu.itba.paw.interfaces.ImageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Repository
public class ImageServiceImpl implements ImageService {

    private final ImageDao imageDao;

    private final static Logger LOGGER = LoggerFactory.getLogger(ImageServiceImpl.class);


    @Autowired
    public ImageServiceImpl(ImageDao imageDao) {
        this.imageDao = imageDao;
    }

    private byte[] convertMultipartFileToByteArray(MultipartFile file) throws IOException {
        return file.getBytes();
    }
    
    @Transactional(readOnly = false)
    @Override
    public int uploadImage(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            LOGGER.atDebug().setMessage("No image provided, returning default image ID").log();
            return -1; // Return -1 to indicate no image
        }
        return uploadImage(convertMultipartFileToByteArray(file));
    }
    
    @Transactional(readOnly = false)
    @Override
    public int uploadImage(byte[] imageBytes) throws IOException {
        if (imageBytes == null || imageBytes.length == 0) {
            LOGGER.atDebug().setMessage("No image bytes provided, returning default image ID").log();
            return -1; // Return -1 to indicate no image
        }
        // Save image as-is to preserve original quality
        return imageDao.uploadImage(imageBytes);
    }
    @Transactional (readOnly = true)
    @Override
    public byte[] getImage(int fkImage) {
        LOGGER.atDebug().setMessage("Getting image {}").addArgument(fkImage).log();

        return imageDao.getImage(fkImage);
    }
}
