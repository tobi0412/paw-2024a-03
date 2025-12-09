package ar.edu.itba.paw.webapp.controller;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;

@Provider
public class CorsResponseFilter implements ContainerResponseFilter {
        @Override
        public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext)
                        throws IOException {
                // TODO: CHECK IPS
                responseContext.getHeaders().putSingle("Access-Control-Allow-Origin", "*");
                responseContext.getHeaders().putSingle("Access-Control-Allow-Credentials", "true");
                responseContext.getHeaders().putSingle("Access-Control-Allow-Headers",
                                "origin, content-type, accept, authorization, if-none-match");
                responseContext.getHeaders().putSingle("Access-Control-Allow-Methods",
                                "GET, POST, PUT, DELETE, OPTIONS, HEAD");

                // Expose cache-related headers so frontend can read them
                responseContext.getHeaders().putSingle("Access-Control-Expose-Headers",
                                "Authorization, Access-Token, Refresh-Token, Link, ETag, Cache-Control, Last-Modified");

                // NO sobrescribir Cache-Control - dejar que cada recurso configure su propia
                // política de cache
                // Los recursos individuales ya configuran sus propios headers de Cache-Control
                // y ETags
        }
}
