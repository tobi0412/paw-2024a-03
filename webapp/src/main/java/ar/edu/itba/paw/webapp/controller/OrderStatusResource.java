package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.models.OrderStatus;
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
@Path("/api/order-status")
@Produces(MediaType.APPLICATION_JSON)
public class OrderStatusResource {

    @GET
    public Response list() {
        List<EnumsDto.OrderStatusDto> statuses = Arrays.stream(OrderStatus.values())
                .filter(s -> s != OrderStatus.NULL)
                .map(EnumsDto.OrderStatusDto::from)
                .collect(Collectors.toList());
        return Response.ok(statuses).build();
    }

    @GET
    @Path("/{code}")
    public Response getByCode(@PathParam("code") int code) {
        OrderStatus status = OrderStatus.getStatusByCode(code);
        if (status == null || status == OrderStatus.NULL) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        EnumsDto.OrderStatusDto dto = EnumsDto.OrderStatusDto.from(status);
        return Response.ok(dto).build();
    }
}