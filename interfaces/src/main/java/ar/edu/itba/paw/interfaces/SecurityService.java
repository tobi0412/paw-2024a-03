package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface SecurityService {
    

    Optional<User> getCurrentUser();
    

    Optional<Chef> getCurrentChef();

}




