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
                .antMatchers(HttpMethod.POST, "/api/chefs/{chefId}").access("@accessValidator.userBelongs(#chefId)") // registrarse
                                                                                                                     // como
                                                                                                                     // chef
                .antMatchers(HttpMethod.PUT, "/api/chefs/{chefId}").access("@accessValidator.userBelongs(#chefId)") // editar
                                                                                                                    // chef
                .antMatchers(HttpMethod.GET, "/api/chefs/{chefId}").permitAll() // ver perfil del chef (incluye sales,
                                                                                // reviews y dishes con MediaType)
                .antMatchers(HttpMethod.GET, "/api/chefs/").permitAll() // listar chefs

                // ========== DISHES ENDPOINTS ==========
                .antMatchers(HttpMethod.PATCH, "/api/dishes/{dishId}").access("@accessValidator.dishBelongs(#dishId)") // editar
                                                                                                                       // plato
                                                                                                                       // (incluye
                                                                                                                       // stock
                                                                                                                       // y
                                                                                                                       // availability
                                                                                                                       // con
                                                                                                                       // MediaType)
                .antMatchers(HttpMethod.GET, "/api/dishes/{dishId}").permitAll() // ver plato específico
                .antMatchers(HttpMethod.POST, "/api/dishes/").authenticated() // crear plato (requiere ser chef)
                .antMatchers(HttpMethod.GET, "/api/dishes/").permitAll() // listar platos

                // ========== ORDERS ENDPOINTS ==========
                .antMatchers(HttpMethod.POST, "/api/orders/{orderId}")
                .access("@accessValidator.orderBelongs(#orderId) or @accessValidator.saleBelongs(#orderId)") // permite
                                                                                                             // comprador
                                                                                                             // (pago/calificar)
                                                                                                             // y chef
                                                                                                             // (rechazar
                                                                                                             // pago)
                .antMatchers(HttpMethod.PATCH, "/api/orders/{orderId}").access("@accessValidator.saleBelongs(#orderId)") // actualizar
                                                                                                                         // estado
                                                                                                                         // del
                                                                                                                         // pedido
                                                                                                                         // (solo
                                                                                                                         // chef,
                                                                                                                         // con
                                                                                                                         // MediaType)
                .antMatchers(HttpMethod.POST, "/api/orders").authenticated() // crear orden (requiere autenticación)
                .antMatchers(HttpMethod.GET, "/api/orders/**").authenticated() // ver órdenes (autorización con
                                                                               // @PreAuthorize en el método)
                // ========== USERS ENDPOINTS ==========
                // Rutas específicas con múltiples segmentos primero

                // Rutas con userId
                .antMatchers(HttpMethod.PUT, "/api/users/{userId}").access("@accessValidator.userBelongs(#userId)") // editar
                                                                                                                    // usuario
                .antMatchers(HttpMethod.PATCH, "/api/users/{userId}").permitAll() // reset password con token (validado
                                                                                  // en el controller)
                .antMatchers(HttpMethod.GET, "/api/users/{userId}").authenticated() // ver usuario específico
                // Rutas sin parámetros - POST y GET con diferentes mime types
                .antMatchers(HttpMethod.POST, "/api/users/").permitAll() // registro de usuario + solicitar password
                                                                         // reset (diferenciado por mime type)
                .antMatchers(HttpMethod.GET, "/api/users/").permitAll() // validar token de reset (diferenciado por mime
                                                                        // type y query param)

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
    public AccessDeniedHandler accessDeniedHandler() {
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
                "x-user-id",
                "X-User-Id",
                "link",
                "Content-Disposition",
                "Content-Language",
                "Location",
                "ETag",
                "Last-Modified",
                "WWW-Authenticate"));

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

    // private WebExpressionAuthorizationManager getAuthManager(final String
    // expression) {
    // final DefaultHttpSecurityExpressionHandler expressionHandler = new
    // DefaultHttpSecurityExpressionHandler();
    // expressionHandler.setApplicationContext(applicationContext);
    // final WebExpressionAuthorizationManager authorizationManager = new
    // WebExpressionAuthorizationManager(expression);
    // authorizationManager.setExpressionHandler(expressionHandler);
    // return authorizationManager;
    // }

}