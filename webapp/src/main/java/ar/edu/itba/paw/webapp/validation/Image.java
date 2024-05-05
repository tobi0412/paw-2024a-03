package ar.edu.itba.paw.webapp.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ImageValidator.class)
@Documented
public @interface Image {


    public String message() default "La imagen debe estar en formato .JPG .JPEG o .PNG";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
