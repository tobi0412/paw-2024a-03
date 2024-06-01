package ar.edu.itba.paw.webapp.form;

import ar.edu.itba.paw.webapp.validation.Image;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class UploadPaymentForm {

    @NotNull
    @Image
    private MultipartFile image;

    public MultipartFile getImage(){
        return image;
    }

    public void setImage(MultipartFile image) {
        this.image = image;
    }

}

