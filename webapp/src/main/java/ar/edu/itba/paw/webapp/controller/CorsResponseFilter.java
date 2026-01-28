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
                
                // Only add CORS headers if this is a cross-origin request (Origin header present)
                // Same-origin requests don't need CORS headers, reducing overhead
                if (origin != null) {
                        // List of allowed origins
                        String allowedOrigin = null;
                        
                        // If origin matches allowed origins, use it
                        if (origin.equals("http://pawserver.it.itba.edu.ar") ||
                            origin.equals("https://pawserver.it.itba.edu.ar")) {
                                allowedOrigin = origin;
                        }
                        
                        // Only add CORS headers if origin is allowed
                        if (allowedOrigin != null) {
                                responseContext.getHeaders().putSingle("Access-Control-Allow-Origin", allowedOrigin);
                                responseContext.getHeaders().putSingle("Access-Control-Allow-Credentials", "true");
                                responseContext.getHeaders().putSingle("Access-Control-Allow-Headers",
                                                "origin, content-type, accept, authorization, if-none-match, accept-language");
                                responseContext.getHeaders().putSingle("Access-Control-Allow-Methods",
                                                "GET, POST, PUT, DELETE, OPTIONS, HEAD");

                                // Expose cache-related headers and pagination headers so frontend can read them
                                responseContext.getHeaders().putSingle("Access-Control-Expose-Headers",
                                                "access-token, refresh-token, x-user-id, Link, ETag, Cache-Control, Last-Modified, X-Total-Count, X-Total-Pages, X-Current-Page, X-Page-Size");
                        }
                }
        }
}
