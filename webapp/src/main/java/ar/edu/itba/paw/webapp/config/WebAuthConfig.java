package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.PawUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.concurrent.TimeUnit;

@EnableWebSecurity
@ComponentScan({ "ar.edu.itba.paw.webapp.auth" })
@Configuration
public class WebAuthConfig extends WebSecurityConfigurerAdapter {

    @Value("classpath:key.txt")
    private Resource keyFile;

    @Autowired
    private PawUserDetailsService userDetailsService;

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        super.configure(auth);
        auth.userDetailsService(userDetailsService);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.sessionManagement()
                    .invalidSessionUrl("/login")
                .and().authorizeHttpRequests()
                // TODO: VOLVER A HACERLO DSP DE SEPARAR EL CONTROLLER
                    .requestMatchers("/getImage/{imageId}","/landing/","/").permitAll()
                    .requestMatchers("/register","/login").anonymous()
//                    .requestMatchers("/landing").hasAnyRole("ROLE_USER")
//                    .requestMatchers("/post/edit").hasAnyRole("editor")
//                    .requestMatchers("/post/edit").hasAuthority("$u.id = $userId") ??
                    .anyRequest().authenticated()
                .and().formLogin()
                    .usernameParameter("mail")
                    .passwordParameter("password")
                    .loginPage("/login")
                    .defaultSuccessUrl("/landing/", true)
                    .failureUrl("/login?error")
                    .loginProcessingUrl("/login")
                .and().rememberMe()
                    .rememberMeParameter("rememberme")
                    .userDetailsService(userDetailsService)
                    .key(keyFile.toString())
                    .tokenValiditySeconds((int) TimeUnit.DAYS.toSeconds(30))
                .and().logout()
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login?logout")
                .and().exceptionHandling()
                    .accessDeniedPage("/errors/403")
                .and().csrf().disable();
    }

    @Override
    public void configure(WebSecurity web) {
        web.ignoring().requestMatchers("/css/**", "/js/**", "/media/**", "favicon.ico", "/getImage/",  "/errors/403");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}