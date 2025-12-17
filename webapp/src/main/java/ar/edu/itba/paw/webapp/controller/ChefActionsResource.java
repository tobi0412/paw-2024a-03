package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.SecurityUtils;
import ar.edu.itba.paw.webapp.dto.ChefDto;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Optional;

@Component
@Path("/api/chefs")
public class ChefActionsResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChefActionsResource.class);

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

    @POST
    @Path("/{chefId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerChef(@PathParam("chefId") int chefId,
                                 @FormDataParam("image") final InputStream imageInputStream,
                                 @FormDataParam("neighborhoodId") int neighborhoodId,
                                 @FormDataParam("address") String address,
                                 @FormDataParam("description") String description,
                                 @FormDataParam("cash") boolean cash,
                                 @FormDataParam("transfer") boolean transfer,
                                 @FormDataParam("cbu") String cbu) throws IOException {
        
        // Get the authenticated user from JWT token
        User user = SecurityUtils.getCurrentUser(userService);
        if (user.getId() != chefId) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}").build();
        }

        if(user.isIsChef()) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"User is already chef\"}")
                    .build();
        }
        
        LOGGER.info("registerChef called for userId: {}", user.getFirstName());

        // Validate neighborhood
        Optional<Neighborhood> neighborhoodOpt = neighborhoodService.getNeighborhood(neighborhoodId);
        if (neighborhoodOpt.isEmpty()) {
            LOGGER.warn("Invalid neighborhood ID: {}", neighborhoodId);
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Invalid neighborhood ID\"}")
                    .build();
        }
        
        // Convert InputStream to MultipartFile if image provided
        MultipartFile imageFile = null;
        if (imageInputStream != null) {
            byte[] imageBytes = IOUtils.toByteArray(imageInputStream);
            if (imageBytes.length > 0) {
                imageFile = new SimpleMultipartFile("image", "chef-image.jpg", "image/jpeg", imageBytes);
            }
        }
        
        // Create chef (includes setting user as chef)
        Chef chef = chefService.registerChefComplete(
                user,
                neighborhoodOpt.get(),
                address,
                imageFile,
                description,
                cash,
                transfer,
                cbu
        );
        
        if (chef != null) {
            URI location = uriInfo.getBaseUriBuilder()
                    .path("api/chefs")  // Corregido: plural "chefs" en lugar de "chef"
                    .path(String.valueOf(chef.getId()))
                    .build();

            ChefDto dto = ChefDto.fromChef(uriInfo, chef);
            
            LOGGER.info("Chef created successfully with ID: {}", chef.getId());
            return Response.created(location).entity(dto).build();
        } else {
            LOGGER.error("Failed to create chef");
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Failed to create chef\"}")
                    .build();
        }
    }

    public static class EditChefRequest { public String firstName; public String lastName; public String phone; public String address; public String description; public int neighborhoodId; public boolean cash; public boolean transfer; public String cbu; }

    // PUT PARA EDITAR EL CHEF
    @PUT
    @Path("/{chefId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response editChef(@PathParam("chefId") int chefId,
                             @FormDataParam("image") final InputStream imageInputStream,
                             @FormDataParam("firstName") String firstName,
                             @FormDataParam("lastName") String lastName,
                             @FormDataParam("phone") String phone,
                             @FormDataParam("address") String address,
                             @FormDataParam("description") String description,
                             @FormDataParam("neighborhoodId") int neighborhoodId,
                             @FormDataParam("cash") boolean cash,
                             @FormDataParam("transfer") boolean transfer,
                             @FormDataParam("cbu") String cbu) throws IOException {

        // Get the authenticated chef from JWT token
        Chef chef;
        try {
            chef = SecurityUtils.getCurrentChef(userService, chefService);
        } catch (SecurityException e) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"User not authenticated\"}").build();
        } catch (ClassCastException e) {
            return Response.status(Response.Status.FORBIDDEN).entity("{\"error\": \"User is not a chef\"}").build();
        }
        if (chef == null || chefId != chef.getId()) {
            return Response.status(Response.Status.UNAUTHORIZED).entity("{\"error\": \"Chef not found\"}").build();
        }

        // Convertir InputStream a MultipartFile sólo si se envió una nueva imagen
        MultipartFile imageFile = null;
        if (imageInputStream != null) {
            byte[] imageBytes = IOUtils.toByteArray(imageInputStream);
            if (imageBytes.length > 0) {
                imageFile = new SimpleMultipartFile("image", "chef-image.jpg", "image/jpeg", imageBytes);
            }
        }

        Chef edited = chefService.editChef(chef.getId(), firstName, lastName, phone, address, description,
                neighborhoodId, imageFile, cash, transfer, cbu);
        return Response.ok(ChefDto.fromChef(uriInfo, edited)).build();
    }
}


