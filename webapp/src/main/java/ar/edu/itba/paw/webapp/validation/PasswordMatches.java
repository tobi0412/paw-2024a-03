package ar.edu.itba.paw.webapp.validation;

import ar.edu.itba.paw.webapp.validation.ImageValidator;
import ar.edu.itba.paw.webapp.validation.PasswordValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordValidator.class)
@Documented
public @interface PasswordMatches {


    public String message() default "Las contraseñas deben coincidir";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
