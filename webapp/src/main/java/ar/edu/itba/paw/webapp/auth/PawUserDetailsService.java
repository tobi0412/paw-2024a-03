package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class PawUserDetailsService implements UserDetailsService {
    private UserService us;
    private final Pattern BCRYPT_PATTERN = Pattern.compile("\\A\\$2a?\\$\\d\\d\\$[./0-9A-Za-z]{53}");
    @Autowired
    public PawUserDetailsService(final UserService us){
        this.us = us;
    }

    @Override
    public UserDetails loadUserByUsername(String mail) throws UsernameNotFoundException {

        System.out.println("Voy a buscar el user de mail: "+mail);

        User user = us.findByMail(mail).orElseThrow(()->new UsernameNotFoundException("No user named "+mail));

        System.out.println("Nombre " +user.getFirst_name() +" pass " + user.getPassword()+" phone " +user.getPhone_number());

        // migrar las claves de texto a encriptadas
//        if(!BCRYPT_PATTERN.matcher(user.getPassword()).matches()){
//            // TODO: update password with hashed version
//
//            // us.changePassword(user.getEmail(), user.getPassword());
//        }

        // todo: arreglar
        List<GrantedAuthority> roles = Arrays.asList(
                new SimpleGrantedAuthority("ROLE_USER"),
                new SimpleGrantedAuthority("ROLE_GRANDMA"),
                new SimpleGrantedAuthority("ROLE_ADMIN")
        );
        return new PawUserDetails(user.getEmail(),user.getPassword(), roles);

    }

}


