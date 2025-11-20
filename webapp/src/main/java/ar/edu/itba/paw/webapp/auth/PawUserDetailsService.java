package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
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

        User user = us.findByMail(mail).orElseThrow(()->new UsernameNotFoundException("No user named "+mail));

        if(!BCRYPT_PATTERN.matcher(user.getPassword()).matches()){
             us.changePassword(user.getEmail(), user.getPassword());
             loadUserByUsername(user.getEmail());
        }

        List<GrantedAuthority> roles = new ArrayList<>();
        roles.add(new SimpleGrantedAuthority("ROLE_PROFILE"));
        roles.add(new SimpleGrantedAuthority("ROLE_USER"));
        if(user.isIsChef()){
            roles.add(new SimpleGrantedAuthority("ROLE_EDITCHEFPROFILE"));
            roles.add(new SimpleGrantedAuthority("ROLE_CHEF"));
        }else{
            roles.add(new SimpleGrantedAuthority("ROLE_EDITUSERPROFILE"));
        }
        return new PawUserDetails(user.getEmail(), user.getPassword(), user.getId(), roles);

    }

}


