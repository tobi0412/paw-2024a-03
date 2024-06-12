package ar.edu.itba.paw.webapp.validation;

import ar.edu.itba.paw.webapp.form.UserForm;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;

public class PasswordValidator implements ConstraintValidator<PasswordMatches, Object> {
    @Override
    public void initialize(PasswordMatches constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(Object obj, ConstraintValidatorContext context) {
        try {
            Field passwordField = obj.getClass().getDeclaredField("password");
            Field repeatPasswordField = obj.getClass().getDeclaredField("repeatPassword");

            passwordField.setAccessible(true);
            repeatPasswordField.setAccessible(true);

            String password = (String) passwordField.get(obj);
            String repeatPassword = (String) repeatPasswordField.get(obj);

            return password != null && password.equals(repeatPassword);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            return false;
        }
    }
}
