package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.EmailAlreadyTakenException;
import ar.edu.itba.paw.interfaces.exceptions.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    private final static Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);


    @Autowired
    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<User> findById(int id) {
        LOGGER.atDebug().setMessage("Searching user {}").addArgument(id).log();
        return userDao.findById(id);
    }

    @Transactional (readOnly = true)
    @Override
    public User findByIdOrThrow(int id) {
        LOGGER.atDebug().setMessage("Searching user {}").addArgument(id).log();
        return userDao.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }


    @Transactional (readOnly = false)
    @Override
    public User register(String firstName, String lastName, String email, String password, String phone) {
        LOGGER.atDebug()
                .setMessage("Register user with name:{}, surname: {}, mail: {}, phone: {}")
                .addArgument(firstName)
                .addArgument(lastName)
                .addArgument(email)
                .addArgument(phone)
                .log();
        
        // Validate email availability
        if (!mailAvailable(email)) {
            throw new EmailAlreadyTakenException(email);
        }
        
        User user = userDao.register(firstName,lastName,email,passwordEncoder.encode(password),phone);
        if(user == null){
            LOGGER.atError().setMessage("Error registering user with mail: {}").addArgument(email).log();
            throw new RuntimeException("Error registering user");
        }
        return user;
    }

    @Transactional (readOnly = true)
    @Override
    public boolean mailAvailable(final String mail){
        LOGGER.atDebug().setMessage("Checking if mail {} is available").addArgument(mail).log();
        return userDao.mailAvailable(mail);
    }

    @Transactional (readOnly = true)
    @Override
    public Optional<User> findByMail(String mail) {
        LOGGER.atDebug().setMessage("Searching user with mail {}").addArgument(mail).log();
        return userDao.findByMail(mail);
    }

    @Transactional (readOnly = false)
    @Override
    public void changePassword(String email,String password){
        LOGGER.atDebug().setMessage("Changing password for user with email: {}").addArgument(email).log();
        userDao.changePassword(email,passwordEncoder.encode(password));
    }

    @Transactional (readOnly = false)
    @Override
    public void setIsChef(int idUser){
        LOGGER.atDebug().setMessage("Set chef for user with id: {}").addArgument(idUser).log();
        userDao.setIsChef(idUser);
    }

    @Transactional(readOnly = true)
    @Override
    public String getUserName(int idUser){
        return userDao.getUserName(idUser);
    }

    @Transactional(readOnly = false)
    @Override
    public User editUser(int id, String firstName, String lastName, String phone){
        // Validate user exists
        Optional<User> userOpt = userDao.findById(id);
        if (!userOpt.isPresent()) {
            throw new UserNotFoundException(id);
        }
        
        return userDao.editUser(id, firstName, lastName, phone);
    }
}
