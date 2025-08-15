//package ar.edu.itba.paw.webapp.config;
//
//import org.glassfish.jersey.jackson.JacksonFeature;
//import org.glassfish.jersey.server.ResourceConfig;
//import org.glassfish.jersey.server.spring.scope.RequestContextFilter;
//import org.glassfish.jersey.media.multipart.MultiPartFeature;
//import org.springframework.stereotype.Component;
//
//@Component
//public class JerseyConfig extends ResourceConfig {
//    public JerseyConfig() {
//        register(RequestContextFilter.class);
//        register(JacksonFeature.class);
//        register(MultiPartFeature.class);
//        packages("ar.edu.itba.paw.webapp.controller");
//    }
//}
//
//
