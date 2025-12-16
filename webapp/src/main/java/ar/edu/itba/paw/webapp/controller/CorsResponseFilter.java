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
                // Get the origin from the request
                String origin = requestContext.getHeaderString("Origin");
                
                // List of allowed origins
                String allowedOrigin = "http://localhost:3000"; // Default for development
                
                // If origin is present and matches allowed origins, use it
                if (origin != null && (origin.equals("http://localhost:3000") || 
                                       origin.equals("http://pawserver.it.itba.edu.ar") ||
                                       origin.equals("https://pawserver.it.itba.edu.ar"))) {
                    allowedOrigin = origin;
                }
                
                responseContext.getHeaders().putSingle("Access-Control-Allow-Origin", allowedOrigin);
                responseContext.getHeaders().putSingle("Access-Control-Allow-Credentials", "true");
                responseContext.getHeaders().putSingle("Access-Control-Allow-Headers",
                                "origin, content-type, accept, authorization, if-none-match");
                responseContext.getHeaders().putSingle("Access-Control-Allow-Methods",
                                "GET, POST, PUT, DELETE, OPTIONS, HEAD");

                // Expose cache-related headers and pagination headers so frontend can read them
                responseContext.getHeaders().putSingle("Access-Control-Expose-Headers",
                                "access-token, refresh-token, x-user-id, Link, ETag, Cache-Control, Last-Modified, X-Total-Count, X-Total-Pages, X-Current-Page, X-Page-Size");

                // NO sobrescribir Cache-Control - dejar que cada recurso configure su propia
                // política de cache
                // Los recursos individuales ya configuran sus propios headers de Cache-Control
                // y ETags
        }
}
