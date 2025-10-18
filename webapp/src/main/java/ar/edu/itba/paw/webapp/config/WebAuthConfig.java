package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.expression.DefaultHttpSecurityExpressionHandler;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.*;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import static java.nio.charset.StandardCharsets.UTF_8;

@EnableWebSecurity
@ComponentScan({ "ar.edu.itba.paw.webapp.auth" })
@Configuration
public class WebAuthConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private PawUserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private JwtAuthorizationFilter jwtAuthorizationFilter;
    @Autowired
    private AccessValidator accessValidator;

//    @Autowired
//    private AccessControl accessControl;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .cors()
                .and()
                .csrf().disable()
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                // request para todos y todas
                .antMatchers("/api/categories/**").permitAll()
                .antMatchers("/api/neighborhoods/**").permitAll()
                .antMatchers("/api/images/**").permitAll()
                .antMatchers("/api/payment-methods/**").permitAll()
                .antMatchers("/api/order-status/**").permitAll()
                .antMatchers("/api/steps/**").permitAll()

                // algunos que son libres y otros autenticado
                // CHEFS ENDPOINTS
                .antMatchers(HttpMethod.GET , "/api/chefs/").permitAll() // todos pueden ver los chefs
                .antMatchers(HttpMethod.GET , "/api/chefs/{chefId}/**").permitAll() // todos pueden ver el perfil del chef y sus reviews
                .antMatchers(HttpMethod.GET , "/api/chefs/{chefId}/sales").access("@accessValidator.userBelongs(#chefId)")//.authenticated() // solo el chef puede ver sus ventas
                .antMatchers(HttpMethod.POST , "/api/chefs/{chefId}").access("@accessValidator.userBelongs(#chefId)") // para registrarte como chef tenes q estar logeado
                .antMatchers(HttpMethod.PUT , "/api/chefs/{chefId}").access("@accessValidator.userBelongs(#chefId)") // para editar el chef tenes q estar logeado

                // DISHES ENDPOINTS
                .antMatchers(HttpMethod.GET ,"/api/dishes/**").permitAll() // todos pueden ver los platos y el detalle
                .antMatchers(HttpMethod.POST , "/api/dishes/").authenticated() // solo el chef puede crear platos para su perfil
                .antMatchers(HttpMethod.PATCH , "/api/dishes/stock/{dishId}").access("@accessValidator.dishBelongs(#dishId)") // solo el chef puede editar sus platos
                .antMatchers(HttpMethod.PATCH , "/api/dishes/availability/{dishId}").access("@accessValidator.dishBelongs(#dishId)") // solo el chef puede editar sus platos

                // ORDERS ENDPOINTS
                .antMatchers(HttpMethod.GET, "/api/orders/{orderId}/**").access("@accessValidator.orderBelongs(#orderId)") // solo el chef o el usuario dueño del order pueden ver el order
                .antMatchers(HttpMethod.POST , "/api/orders/payment/{orderId}").access("@accessValidator.orderBelongs(#orderId)")
                .antMatchers(HttpMethod.POST , "/api/orders/review/{orderId}").access("@accessValidator.orderBelongs(#orderId)")
                .antMatchers(HttpMethod.POST , "/api/orders/receipt/{orderId}").access("@accessValidator.orderBelongs(#orderId)")

                // USERS ENDPOINTS
                .antMatchers(HttpMethod.POST, "/api/users/").permitAll()
                .antMatchers(HttpMethod.GET, "/api/users/**").authenticated()
                .antMatchers(HttpMethod.PUT, "/api/users/{userId}").access("@accessValidator.userBelongs(#chefId)")

                .and().exceptionHandling().authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
                .and().headers().cacheControl().disable()
                .and()
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(jwtAuthorizationFilter, JwtAuthenticationFilter.class);
    }

    @Override
    public void configure(WebSecurity web) throws Exception {
        web.ignoring().antMatchers("/assets/**", "/favicon.ico", "/static/**");
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return new RestAuthenticationEntryPoint();
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler(){
        return new RestAccessDeniedHandler();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Basic CORS configuration
        configuration.addAllowedOrigin("http://pawserver.it.itba.edu.ar");
        configuration.addAllowedOrigin("http://localhost:5173");
        configuration.addAllowedOrigin("http://localhost:3000");
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        // Allow all methods and headers
        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");

        // Expose authentication headers
        configuration.setExposedHeaders(Arrays.asList(
                "authorization",
                "access-token",
                "refresh-token",
                "link",
                "Content-Disposition",
                "Content-Language",
                "Location",
                "ETag",
                "Last-Modified",
                "WWW-Authenticate"
        ));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    public static String asString(Resource resource) {
        try (Reader reader = new InputStreamReader(resource.getInputStream(), UTF_8)) {
            return FileCopyUtils.copyToString(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

//    private WebExpressionAuthorizationManager getAuthManager(final String expression) {
//        final DefaultHttpSecurityExpressionHandler expressionHandler = new DefaultHttpSecurityExpressionHandler();
//        expressionHandler.setApplicationContext(applicationContext);
//        final WebExpressionAuthorizationManager authorizationManager = new WebExpressionAuthorizationManager(expression);
//        authorizationManager.setExpressionHandler(expressionHandler);
//        return authorizationManager;
//    }

}