package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CookerServiceImpl extends UserServiceImpl implements UserService {
    @Autowired
    public CookerServiceImpl(UserDao userDao, PasswordEncoder passwordEncoder) {
        super(userDao, passwordEncoder);
    }
}
