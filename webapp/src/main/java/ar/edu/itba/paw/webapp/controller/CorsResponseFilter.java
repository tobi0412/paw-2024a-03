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
                String origin = requestContext.getHeaderString("Origin");
                
                if (origin != null) {
                        String allowedOrigin = null;
                        
                        if (origin.equals("http://pawserver.it.itba.edu.ar") ||
                            origin.equals("https://pawserver.it.itba.edu.ar")||
                                origin.equals("http://localhost:3000")){
                                allowedOrigin = origin;
                        }
                        
                        if (allowedOrigin != null) {
                                responseContext.getHeaders().putSingle("Access-Control-Allow-Origin", allowedOrigin);
                                responseContext.getHeaders().putSingle("Access-Control-Allow-Credentials", "true");
                                responseContext.getHeaders().putSingle("Access-Control-Allow-Headers",
                                                "origin, content-type, accept, authorization, if-none-match, accept-language");
                                responseContext.getHeaders().putSingle("Access-Control-Allow-Methods",
                                                "GET, POST, PUT, DELETE, OPTIONS, HEAD");

                                responseContext.getHeaders().putSingle("Access-Control-Expose-Headers",
                                                "access-token, refresh-token, x-user-id, Link, ETag, Cache-Control, Last-Modified, X-Total-Count, X-Total-Pages, X-Current-Page, X-Page-Size");
                        }
                }
        }
}
