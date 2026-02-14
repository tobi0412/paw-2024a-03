package ar.edu.itba.paw.webapp.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.SimpleDriverDataSource;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.jdbc.datasource.init.DatabasePopulator;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;
import org.hibernate.validator.messageinterpolation.ResourceBundleMessageInterpolator;
import org.hibernate.validator.spi.resourceloading.ResourceBundleLocator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

//@EnableCaching
@Configuration
@EnableTransactionManagement
@ComponentScan({ "ar.edu.itba.paw.webapp.controller", "ar.edu.itba.paw.webapp.config", "ar.edu.itba.paw.services", "ar.edu.itba.paw.persistence" })
@PropertySource("classpath:application.properties")
public class WebConfig {

//    @Value("classpath:sql/schema.sql")
//    private Resource schemaSql;
//
//    @Value("classpath:sql/insert.sql")
//    private Resource insertSql;
    @Autowired
    private Environment environment;

    @Bean(name = "basePath")
    public String basePath() {
        return environment.getProperty("base_path");
    }

    @Bean
    public PlatformTransactionManager transactionManager (final EntityManagerFactory emf){
        return new JpaTransactionManager(emf);
    }

    @Bean
    public MessageSource messageSource(){
        final ReloadableResourceBundleMessageSource ms = new ReloadableResourceBundleMessageSource();

        ms.addBasenames("classpath:i18n/messages");
        ms.setDefaultEncoding(StandardCharsets.UTF_8.name());
        ms.setCacheSeconds((int) 5);
        ms.setFallbackToSystemLocale(false); // Don't fallback to system locale
        ms.setUseCodeAsDefaultMessage(false); // Don't use code as default message

        return ms;
    }

    @Bean
    public CommonsMultipartResolver multipartResolver() {
        CommonsMultipartResolver resolver = new CommonsMultipartResolver();
        resolver.setMaxUploadSize(10485760); // 10 MB
        return resolver;
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

//    @Bean(name = "asyncExecutor")
//    public ThreadPoolTaskExecutor asyncExecutor() {
//        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
//        executor.setCorePoolSize(15);
//        executor.setMaxPoolSize(50);
//        executor.setQueueCapacity(100);
//        executor.setThreadNamePrefix("Async-");
//        executor.initialize();
//        return executor;
//    }

    @Bean
    public DataSource dataSource(){
        final SimpleDriverDataSource ds = new SimpleDriverDataSource();

        ds.setDriverClass(org.postgresql.Driver.class);
        
        // PRODUCCIÓN - Base de datos de la cátedra
//        ds.setUrl("jdbc:postgresql://10.16.1.110/paw-2024a-03");
//        ds.setUsername("paw-2024a-03");
//        ds.setPassword(System.getenv("PAW_DB_PASSWORD"));
        
//         DESARROLLO LOCAL (comentado para deployment)
         ds.setUrl("jdbc:postgresql://localhost/paw");
         ds.setUsername("root");
         ds.setPassword(System.getenv("PAW_DB_PASSWORD"));
//
        return ds;
    }

    @Bean
    public DataSourceInitializer dsInitializer(DataSource ds) {
        final DataSourceInitializer initializer = new DataSourceInitializer();
        initializer.setDataSource(ds);
        initializer.setDatabasePopulator(dsPopulator());
        return initializer;
    }

    @Bean
    protected DatabasePopulator dsPopulator() {
        final ResourceDatabasePopulator populator = new ResourceDatabasePopulator();

//        populator.addScript(schemaSql);
//        populator.addScript(insertSql);

        return populator;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        final LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setPackagesToScan("ar.edu.itba.paw.models");
        emf.setDataSource(dataSource());

        JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        emf.setJpaVendorAdapter(vendorAdapter);

        Properties properties = new Properties();
        properties.setProperty("hibernate.hbm2ddl.auto", "update");
        properties.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQL94Dialect");

        //todo: solo en local, no poner esto en produccion (es para debug solamente):
//        properties.setProperty("hibernate.show_sql", "true");
//        properties.setProperty("format_sql", "true");

        emf.setJpaProperties(properties);

        return emf;
    }

    @Bean
    public MethodValidationPostProcessor methodValidationPostProcessor(@Autowired MessageSource messageSource) {
        MethodValidationPostProcessor processor = new MethodValidationPostProcessor();
        
        // Configurar Hibernate Validator para usar el MessageSource de Spring
        ResourceBundleLocator locator = new SpringMessageSourceResourceBundleLocator(messageSource);
        ResourceBundleMessageInterpolator interpolator = new ResourceBundleMessageInterpolator(locator);
        
        javax.validation.ValidatorFactory validatorFactory = javax.validation.Validation.byDefaultProvider()
                .configure()
                .messageInterpolator(interpolator)
                .buildValidatorFactory();
        
        processor.setValidatorFactory(validatorFactory);
        
        return processor;
    }

}
