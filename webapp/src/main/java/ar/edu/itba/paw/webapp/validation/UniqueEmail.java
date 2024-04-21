package ar.edu.itba.paw.webapp.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueEmailValidator.class)
@Documented
public @interface UniqueEmail {

    public String message() default "El mail ya está registrado.";

    Class<?>[] groups() default {}; // Agregar este parámetro

    Class<? extends Payload>[] payload() default {};

}
