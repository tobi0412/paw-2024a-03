package ar.edu.itba.paw.webapp.validation;

import org.springframework.web.multipart.MultipartFile;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class ImageValidator implements ConstraintValidator<Image, MultipartFile>{

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {

        return (file.getContentType().equals("image/jpeg") || file.getContentType().equals("image/jpg") || file.getContentType().equals("image/png"));

    }
}
