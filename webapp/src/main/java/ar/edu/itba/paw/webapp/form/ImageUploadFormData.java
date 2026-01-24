package ar.edu.itba.paw.webapp.form;

import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.validation.constraints.NotNull;
import java.io.InputStream;

public class ImageUploadFormData {
    
    @FormDataParam("image")
    @NotNull(message = "{validation.imageUploadFormData.image.required}")
    private InputStream imageInputStream;

    public InputStream getImageInputStream() {
        return imageInputStream;
    }

    public void setImageInputStream(InputStream imageInputStream) {
        this.imageInputStream = imageInputStream;
    }
}

