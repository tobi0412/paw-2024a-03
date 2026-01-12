package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.UserAlreadyChefException;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class UserAlreadyChefExceptionMapper implements ExceptionMapper<UserAlreadyChefException> {
    @Override
    public Response toResponse(UserAlreadyChefException exception) {
        return Response.status(Response.Status.CONFLICT)
                .entity("{\"error\": \"" + exception.getMessage() + "\"}")
                .build();
    }
}

