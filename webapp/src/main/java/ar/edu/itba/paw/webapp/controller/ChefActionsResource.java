package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.webapp.dto.ChefDto;
import ar.edu.itba.paw.webapp.form.ChefEditFormData;
import ar.edu.itba.paw.webapp.form.ChefRegisterFormData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.net.URI;

@Component
@Path("/api/chefs")
public class ChefActionsResource {

    private final ChefService chefService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ChefActionsResource(ChefService chefService) {
        this.chefService = chefService;
    }

    @POST
    @Path("/{chefId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerChef(@PathParam("chefId") int chefId,
                                 @Valid @BeanParam ChefRegisterFormData formData) throws IOException {
        
        Chef chef = chefService.registerChef(
                chefId,
                formData.getNeighborhoodId(),
                formData.getAddress(),
                formData.getImageInputStream(),
                formData.getDescription(),
                formData.getCash(),
                formData.getTransfer(),
                formData.getCbu()
        );

        URI location = uriInfo.getBaseUriBuilder()
                .path("api/chefs")
                .path(String.valueOf(chef.getId()))
                .build();

        ChefDto dto = ChefDto.fromChef(uriInfo, chef);
        return Response.created(location).entity(dto).build();
    }

    // PUT PARA EDITAR EL CHEF
    @PUT
    @Path("/{chefId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response editChef(@PathParam("chefId") int chefId,
                             @Valid @BeanParam ChefEditFormData formData) throws IOException {

        Chef edited = chefService.editChef(
                chefId,
                formData.getFirstName(),
                formData.getLastName(),
                formData.getPhone(),
                formData.getAddress(),
                formData.getDescription(),
                formData.getNeighborhoodId(),
                formData.getImageInputStream(),
                formData.getCash(),
                formData.getTransfer(),
                formData.getCbu()
        );

        return Response.ok(ChefDto.fromChef(uriInfo, edited)).build();
    }
}


