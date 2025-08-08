package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.PawUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.access.expression.DefaultHttpSecurityExpressionHandler;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;
import org.springframework.util.FileCopyUtils;

import java.io.*;
import java.util.concurrent.TimeUnit;

import static java.nio.charset.StandardCharsets.UTF_8;

@EnableWebSecurity
@ComponentScan({ "ar.edu.itba.paw.webapp.auth" })
@Configuration
public class WebAuthConfig extends WebSecurityConfigurerAdapter {

    @Value("classpath:key.txt")
    private Resource keyFile;


    @Autowired
    private PawUserDetailsService userDetailsService;
    private final ApplicationContext applicationContext;
    @Autowired
    public WebAuthConfig(ApplicationContext applicationContext){
        this.applicationContext = applicationContext;
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        super.configure(auth);
        auth.userDetailsService(userDetailsService);
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.sessionManagement()
                    .invalidSessionUrl("/login")
                .and().authorizeHttpRequests()
                    .antMatchers("/api/**").permitAll()
                    .antMatchers("/getImage/{imageId}","/","/{page}","/landingDish/{page}","/landingDish/","/landingDish","/landingChef","/landingChef/{page}","/dish/showSelectedDish/{dishId}","/chefMenu/{userId}","/searchDish","/landingChef/","/searchChef").permitAll()
                    .antMatchers("/register","/login").anonymous()
                    .antMatchers("/profile/changePassword","/profile/myProfile","/profile/myOrders").hasAnyRole("PROFILE")
                    .antMatchers("/profile/editChefProfile").hasAnyRole("EDITCHEFPROFILE")
                    .antMatchers("/profile/editUserProfile","/profile/registerChef").hasAnyRole("EDITUSERPROFILE")
                    .antMatchers("/profile/updateStatusPayment/{idOrder}/{newStatus}").access(getAuthManager("hasAnyRole('PROFILE') and @accessValidator.orderBelongs(#idOrder)"))
                    .antMatchers("/order/orderDetail/{idOrder}").access(getAuthManager("hasAnyRole('PROFILE') and @accessValidator.orderBelongs(#idOrder)"))
                    .antMatchers("/profile/myOrders/rateOrder/{idOrder}"  ).access(getAuthManager("hasAnyRole('PROFILE') and @accessValidator.orderBelongsAndFinished(#idOrder)"))
                    .antMatchers("/order/saleDetail/{saleId}").access(getAuthManager("hasAnyRole('CHEF') and @accessValidator.saleBelongs(#saleId)"))
                    .antMatchers("/chef/myDishes","/dish/createDish","/chef/mySales","/chef/mySales/{code}").hasAnyRole("CHEF")
                    .antMatchers("/chefMenu/makeOrder","/chefMenu/{chef}/makeOrder","/chefMenu/{chef}/makeOrderRating").hasAnyRole("USER")
                    .antMatchers("/chef/updateStockDish/{dishId}","/chef/deleteDish/{dishId}","/chef/changeAvailability/{dishId}","/chef/editDish/{dishId}").access(getAuthManager("hasAnyRole('CHEF') and @accessValidator.dishBelongs(#dishId)"))
                    .antMatchers("/chef/updateStatusPayment/{idOrder}/{newStatus}").access(getAuthManager("hasAnyRole('CHEF') and @accessValidator.saleBelongs(#idOrder)"))
                    .antMatchers("/chefMenu/confirmedOrder/{idOrder}").access(getAuthManager("hasAnyRole('PROFILE') and @accessValidator.orderBelongs(#idOrder)"))
                    .anyRequest().authenticated()
                .and().formLogin()
                    .usernameParameter("mail")
                    .passwordParameter("password")
                    .loginPage("/login")
                    .defaultSuccessUrl("/", true)
                    .failureUrl("/login?error")
                    .loginProcessingUrl("/login")
                .and().rememberMe()
                    .rememberMeParameter("rememberme")
                    .userDetailsService(userDetailsService)
                    .key(asString(keyFile))
                    .tokenValiditySeconds((int) TimeUnit.DAYS.toSeconds(30))
                .and().logout()
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login?logout")
                .and().exceptionHandling()
                    .accessDeniedPage("/errors/403")
                .and().csrf().disable();

        // Allow CORS preflight
        http.cors();
    }

    @Override
    public void configure(WebSecurity web) {
        web.ignoring().requestMatchers("/css/**", "/js/**", "/media/**", "favicon.ico", "/getImage/",  "/errors/403");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    public static String asString(Resource resource) {
        try (Reader reader = new InputStreamReader(resource.getInputStream(), UTF_8)) {
            return FileCopyUtils.copyToString(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private WebExpressionAuthorizationManager getAuthManager(final String expression) {
        final DefaultHttpSecurityExpressionHandler expressionHandler = new DefaultHttpSecurityExpressionHandler();
        expressionHandler.setApplicationContext(applicationContext);
        final WebExpressionAuthorizationManager authorizationManager = new WebExpressionAuthorizationManager(expression);
        authorizationManager.setExpressionHandler(expressionHandler);
        return authorizationManager;
    }

}