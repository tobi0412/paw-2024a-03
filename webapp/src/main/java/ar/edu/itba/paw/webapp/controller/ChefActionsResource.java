package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.dto.ChefDto;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;

@Component
@Path("/api/chef")
public class ChefActionsResource {

    public static class RegisterChefForm {
        public int neighborhoodId; public String address; public String description; public boolean cash; public boolean transfer; public String cbu;
    }

    private final ChefService chefService;
    private final NeighborhoodService neighborhoodService;
    private final UserService userService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ChefActionsResource(ChefService chefService, NeighborhoodService neighborhoodService, UserService userService) {
        this.chefService = chefService;
        this.neighborhoodService = neighborhoodService;
        this.userService = userService;
    }

//    POST PARA CREAR EL CHEF
    @POST
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerChef(@FormDataParam("image") MultipartFile image,
                                 @FormDataParam("neighborhoodId") int neighborhoodId,
                                 @FormDataParam("address") String address,
                                 @FormDataParam("description") String description,
                                 @FormDataParam("cash") boolean cash,
                                 @FormDataParam("transfer") boolean transfer,
                                 @FormDataParam("cbu") String cbu) throws IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        User u = userService.findByMail(auth.getName()).orElse(null);
        if (u == null) return Response.status(Response.Status.UNAUTHORIZED).build();

        chefService.registerChef(u, neighborhoodService.getNeighborhood(neighborhoodId).orElse(null), address, image, description, cash, transfer, cbu);
        return Response.status(Response.Status.CREATED).build();
    }

    public static class EditChefRequest { public String firstName; public String lastName; public String phone; public String address; public String description; public int neighborhoodId; public boolean cash; public boolean transfer; public String cbu; }

    // PUT PARA EDITAR EL CHEF
    @PUT
    @Path("/")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response editChef(@FormDataParam("image") MultipartFile image,
                             @FormDataParam("firstName") String firstName,
                             @FormDataParam("lastName") String lastName,
                             @FormDataParam("phone") String phone,
                             @FormDataParam("address") String address,
                             @FormDataParam("description") String description,
                             @FormDataParam("neighborhoodId") int neighborhoodId,
                             @FormDataParam("cash") boolean cash,
                             @FormDataParam("transfer") boolean transfer,
                             @FormDataParam("cbu") String cbu) throws IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        User u = userService.findByMail(auth.getName()).orElse(null);
        if (u == null) return Response.status(Response.Status.UNAUTHORIZED).build();
        Chef chef = (Chef) u;

        Chef edited = chefService.editChef(chef.getId(), firstName, lastName, phone, address, description, neighborhoodId, image, cash, transfer, cbu);
        return Response.ok(ChefDto.fromChef(uriInfo, edited)).build();
    }
}


