package ar.edu.itba.paw.webapp.controller;

import ar.edu.itba.paw.interfaces.ImageDao;
import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.webapp.dto.ImageDto;
import ar.edu.itba.paw.webapp.form.ImageUploadFormData;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.io.IOException;
import java.net.URI;

@Component
@Path("/api/images")
public class ImageResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(ImageResource.class);
    // Cache por 1 año (imágenes son inmutables una vez creadas)
    private static final int CACHE_MAX_AGE = 31536000; // 365 días

    private final ImageService imageService;
    private final ImageDao imageDao;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ImageResource(ImageService imageService, ImageDao imageDao) {
        this.imageService = imageService;
        this.imageDao = imageDao;
    }

    @GET
    @Path("/{imageId:\\d+}")
    @Produces({ "image/jpeg", "image/png", "image/gif", "image/webp" })
    public Response getImageById(@PathParam("imageId") int imageId, @Context final Request request) throws IOException {
        LOGGER.info("getImageById called with imageId: {}", imageId);

        byte[] imageBytes = imageService.getImage(imageId);

        // Cache condicional: generar ETag basado en el contenido de la imagen (bytes)
        // Usamos el hash de los bytes para garantizar que el mismo contenido siempre produzca el mismo ETag
        // Incluimos el imageId en el prefijo para que diferentes imágenes tengan ETags diferentes
        String etagValue = CacheUtils.generateEtagFromBytes(imageBytes, "|images|" + imageId + "|");
        EntityTag etag = new EntityTag(etagValue);

        // Evaluar precondiciones - si el cliente tiene el mismo ETag, devolver 304
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            LOGGER.debug("Image {} not modified, returning 304", imageId);
            return rb.tag(etag)
                    .type("image/jpeg") // Set Content-Type to satisfy Accept: image/* header
                    .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                    .build();
        }

        // Cache no condicional + condicional: las imágenes tienen IDs únicos y ETags
        // El cache no condicional permite cache agresivo, el ETag permite validación cuando sea necesario
        LOGGER.debug("Returning image {} with cache headers (conditional + unconditional)", imageId);
        return Response.ok(imageBytes)
                .tag(etag)
                .type("image/jpeg")
                .cacheControl(CacheUtils.createCacheControl(CACHE_MAX_AGE, false, false, false, false))
                .build();
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response postImage(@Valid @BeanParam ImageUploadFormData formData) throws IOException {
        LOGGER.info("postImage called");

        byte[] imageBytes = IOUtils.toByteArray(formData.getImageInputStream());

        int imageId = imageDao.uploadImage(imageBytes);

        URI createdUri = uriInfo.getBaseUriBuilder().path("/api/images").path(String.valueOf(imageId)).build();

        ImageDto dto = createImageDto(imageId);

        return Response.created(createdUri).entity(dto).build();
    }

    // todo ver que onda esto
    private ImageDto createImageDto(int imageId) {
        // Use reflection to create DTO since Image constructor doesn't set ID
        ImageDto dto = new ImageDto();
        try {
            java.lang.reflect.Field idField = dto.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(dto, imageId);

            java.lang.reflect.Field urlField = dto.getClass().getDeclaredField("contentUrl");
            urlField.setAccessible(true);
            urlField.set(dto, "/api/images/" + imageId);
        } catch (Exception e) {
            LOGGER.error("Error creating ImageDto", e);
            throw new RuntimeException("Error creating ImageDto", e);
        }
        return dto;
    }
}
