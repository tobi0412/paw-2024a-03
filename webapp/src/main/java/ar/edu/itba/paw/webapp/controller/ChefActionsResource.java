package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ChefService;
import ar.edu.itba.paw.interfaces.NeighborhoodService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.dto.ChefDto;
import ar.edu.itba.paw.webapp.util.SimpleMultipartFile;
import org.apache.commons.io.IOUtils;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Optional;

@Component
@Path("/api/chef")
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
    @Path("/{userId}")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response registerChef(@PathParam("userId") int userId,
                                 @FormDataParam("image") final InputStream imageInputStream,
                                 @FormDataParam("neighborhoodId") int neighborhoodId,
                                 @FormDataParam("address") String address,
                                 @FormDataParam("description") String description,
                                 @FormDataParam("cash") boolean cash,
                                 @FormDataParam("transfer") boolean transfer,
                                 @FormDataParam("cbu") String cbu) throws IOException {
        
        LOGGER.info("registerChef called for userId: {}", userId);

        // Get user by ID
        Optional<User> userOpt = userService.findById(userId);
        if (!userOpt.isPresent()) {
            LOGGER.warn("User not found with ID: {}", userId);
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Invalid user ID\"}")
                    .build();
        }
        
        User user = userOpt.get();
        
        // Validate neighborhood
        Optional<Neighborhood> neighborhoodOpt = neighborhoodService.getNeighborhood(neighborhoodId);
        System.out.println("Neighborhood ID: " + neighborhoodId + ", Found: " + neighborhoodOpt.isPresent());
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
        
        // Create chef
        Chef chef = chefService.registerChef(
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
                    .path("api/chef")
                    .path(String.valueOf(chef.getId()))
                    .build();

            userService.setIsChef(userId);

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


