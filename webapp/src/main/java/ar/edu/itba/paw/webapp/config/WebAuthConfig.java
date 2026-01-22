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
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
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
@EnableGlobalMethodSecurity(prePostEnabled = true)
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

    // @Autowired
    // private AccessControl accessControl;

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

                // ========== RUTAS PÚBLICAS (sin autenticación) ==========
                .antMatchers("/api/categories/**").permitAll()
                .antMatchers("/api/neighborhoods/**").permitAll()
                .antMatchers("/api/images/**").permitAll()
                .antMatchers("/api/payment-methods/**").permitAll()
                .antMatchers("/api/order-status/**").permitAll()
                .antMatchers("/api/steps/**").permitAll()

                // ========== CHEFS ENDPOINTS ==========
                .antMatchers(HttpMethod.POST, "/api/chefs/{chefId}").access("@accessValidator.userBelongs(#chefId)")
                .antMatchers(HttpMethod.PUT, "/api/chefs/{chefId}").access("@accessValidator.chefBelongs(#chefId)")
                .antMatchers(HttpMethod.GET, "/api/chefs/{chefId}").permitAll()
                .antMatchers(HttpMethod.GET, "/api/chefs/").permitAll()

                // ========== DISHES ENDPOINTS ==========
                .antMatchers(HttpMethod.PUT, "/api/dishes/{dishId}").access("@accessValidator.dishBelongs(#dishId)")
                .antMatchers(HttpMethod.PATCH, "/api/dishes/{dishId}").access("@accessValidator.dishBelongs(#dishId)")
                .antMatchers(HttpMethod.GET, "/api/dishes/{dishId}").permitAll()
                .antMatchers(HttpMethod.POST, "/api/dishes/").hasRole("CHEF")
                .antMatchers(HttpMethod.GET, "/api/dishes/").permitAll()

                // ========== USERS ENDPOINTS ==========
                .antMatchers(HttpMethod.PUT, "/api/users/{userId}").access("@accessValidator.userBelongs(#userId)")
                .antMatchers(HttpMethod.GET, "/api/users/{userId}/orders/count").access("@accessValidator.userBelongs(#userId)")
                .antMatchers(HttpMethod.GET, "/api/users/{userId}/orders").access("@accessValidator.userBelongs(#userId)")
                .antMatchers(HttpMethod.GET, "/api/users/{userId}").permitAll()
                .antMatchers(HttpMethod.POST, "/api/users").permitAll() // Registro público
                .antMatchers(HttpMethod.PATCH, "/api/users/{userId}").access("@accessValidator.userBelongs(#userId)") // Reset password
                .antMatchers(HttpMethod.GET, "/api/users").permitAll() // Token validation

                // ========== ORDERS ENDPOINTS ==========
                .antMatchers(HttpMethod.PATCH, "/api/orders/{orderId}")
                .access("@accessValidator.orderOrSaleBelongs(#orderId)")
                .antMatchers(HttpMethod.GET, "/api/orders/{orderId}")
                .access("@accessValidator.orderBelongs(#orderId)")
                .antMatchers(HttpMethod.POST, "/api/orders").authenticated()
                .antMatchers(HttpMethod.GET, "/api/orders/**").authenticated()
                
                // ========== CHEF ORDERS ENDPOINTS ==========
                .antMatchers(HttpMethod.GET, "/api/chefs/{chefId}/orders/count").access("@accessValidator.chefBelongs(#chefId)")
                .antMatchers(HttpMethod.GET, "/api/chefs/{chefId}/orders").access("@accessValidator.chefBelongs(#chefId)")
                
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

    @Autowired
    private RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Autowired
    private RestAccessDeniedHandler restAccessDeniedHandler;

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return restAuthenticationEntryPoint;
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return restAccessDeniedHandler;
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

        // Expose authentication headers and pagination headers
        configuration.setExposedHeaders(Arrays.asList(
                "authorization",
                "access-token",
                "refresh-token",
                "x-user-id",
                "X-User-Id",
                "link",
                "Content-Disposition",
                "Content-Language",
                "Location",
                "ETag",
                "Last-Modified",
                "WWW-Authenticate",
                "X-Total-Count",
                "X-Total-Pages",
                "X-Current-Page",
                "X-Page-Size"));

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
}