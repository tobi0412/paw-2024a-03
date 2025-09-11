package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.webapp.dto.EnumsDto;
import org.springframework.stereotype.Component;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Path("/api/payment-methods")
@Produces(MediaType.APPLICATION_JSON)
public class PaymentMethodResource {

    @GET
    public Response list() {
        List<EnumsDto.PaymentMethodDto> methods = Arrays.stream(PaymentMethod.values())
                .filter(m -> m != PaymentMethod.UNDEFINED)
                .map(EnumsDto.PaymentMethodDto::from)
                .collect(Collectors.toList());
        return Response.ok(methods).build();
    }

    @GET
    @Path("/{code}")
    public Response getByCode(@PathParam("code") int code) {
        PaymentMethod method = Arrays.stream(PaymentMethod.values())
                .filter(m -> m.getCode() == code)
                .findFirst()
                .orElse(null);
        
        if (method == null || method == PaymentMethod.UNDEFINED) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        EnumsDto.PaymentMethodDto dto = EnumsDto.PaymentMethodDto.from(method);
        return Response.ok(dto).build();
    }
}