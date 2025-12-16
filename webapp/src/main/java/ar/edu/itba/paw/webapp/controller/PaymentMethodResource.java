package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.OrderService;
import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.webapp.dto.PaymentMethodDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@Path("/api/payment-methods")
@Produces(MediaType.APPLICATION_JSON)
public class PaymentMethodResource {

    private final OrderService orderService;

    @Autowired
    public PaymentMethodResource(OrderService orderService) {
        this.orderService = orderService;
    }

    @GET
    public Response list() {
        List<PaymentMethodDto> methods = orderService.getAllPaymentMethods().stream()
                .map(PaymentMethodDto::from)
                .collect(Collectors.toList());
        return Response.ok(methods).build();
    }

    @GET
    @Path("/{code}")
    public Response getByCode(@PathParam("code") int code) {
        Optional<PaymentMethod> methodOpt = orderService.getPaymentMethodByCode(code);
        if (methodOpt.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        PaymentMethodDto dto = PaymentMethodDto.from(methodOpt.get());
        return Response.ok(dto).build();
    }
}