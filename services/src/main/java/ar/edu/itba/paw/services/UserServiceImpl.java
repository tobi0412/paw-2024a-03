package ar.edu.itba.paw.services;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.EmailAlreadyTakenException;
import ar.edu.itba.paw.interfaces.exceptions.InvalidLanguageException;
import ar.edu.itba.paw.interfaces.exceptions.LanguageChangeNotAllowedException;
import ar.edu.itba.paw.interfaces.exceptions.UserNotFoundException;
import ar.edu.itba.paw.interfaces.exceptions.UserRegistrationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetService passwordResetService;

    private final static Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);


    @Autowired
    public UserServiceImpl(UserDao userDao, @Lazy PasswordResetService passwordResetService) {
        this.userDao = userDao;
        this.passwordEncoder = new BCryptPasswordEncoder();
        this.passwordResetService = passwordResetService;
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
        
        if (!mailAvailable(email)) {
            throw new EmailAlreadyTakenException(email);
        }
        
        User user = userDao.register(firstName,lastName,email,passwordEncoder.encode(password),phone);
        if(user == null){
            LOGGER.atError().setMessage("Error registering user with mail: {}").addArgument(email).log();
            throw new UserRegistrationException();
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

    @Transactional(readOnly = false)
    @Override
    public User editUser(int id, String firstName, String lastName, String phone){
        Optional<User> userOpt = userDao.findById(id);
        if (!userOpt.isPresent()) {
            throw new UserNotFoundException(id);
        }
        
        return userDao.editUser(id, firstName, lastName, phone);
    }

    @Transactional(readOnly = true)
    @Override
    public String getLanguage(int idUser) {
        LOGGER.atDebug().setMessage("Get language for user with id: {}").addArgument(idUser).log();
        return userDao.getLanguage(idUser);
    }

    @Transactional(readOnly = false)
    @Override
    public void setLanguage(int idUser, String language) {
        LOGGER.atDebug().setMessage("Set language {} for user with id: {}").addArgument(language).addArgument(idUser).log();
        
        // Validar que el lenguaje sea "es" o "en"
        if (language == null || (!language.equals("es") && !language.equals("en"))) {
            throw new InvalidLanguageException(language);
        }
        
        userDao.setLanguage(idUser, language);
    }

    @Transactional(readOnly = false)
    @Override
    public void resetPasswordAndUpdateLanguage(int userId, String token, String newPassword, String repeatPassword, String language) {
        LOGGER.atDebug().setMessage("resetPasswordAndUpdateLanguage called: userId={}, token={}, hasPassword={}, language={}")
                .addArgument(userId)
                .addArgument(token != null ? "present" : "null")
                .addArgument(newPassword != null ? "present" : "null")
                .addArgument(language)
                .log();

        boolean languageOnly = (token == null || token.trim().isEmpty())
                && (newPassword == null || newPassword.trim().isEmpty())
                && (language != null && !language.trim().isEmpty());

        if (languageOnly) {
            Integer currentUserId = getCurrentUserIdOrNull();
            if (currentUserId == null || currentUserId != userId) {
                LOGGER.atDebug().setMessage("Language-only update denied: current user does not match requested userId").log();
                throw new LanguageChangeNotAllowedException();
            }
            LOGGER.atDebug().setMessage("Only language provided, updating language only").log();
            setLanguage(userId, language);
            return;
        }

        // Si viene token, intentar reset de contraseña (el servicio valida y lanza si password/repeatPassword vacíos o inválidos)
        if (token != null && !token.trim().isEmpty()) {
            LOGGER.atDebug().setMessage("Token provided, resetting password").log();
            passwordResetService.resetPassword(userId, token, newPassword != null ? newPassword : "", repeatPassword != null ? repeatPassword : "");
        }

        // Si además viene language, actualizarlo también
        if (language != null && !language.trim().isEmpty()) {
            LOGGER.atDebug().setMessage("Language also provided, updating language").log();
            setLanguage(userId, language);
        }
    }

    private Integer getCurrentUserIdOrNull() {
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            return null;
        }
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userDao.findByMail(email).map(User::getId).orElse(null);
    }
}
