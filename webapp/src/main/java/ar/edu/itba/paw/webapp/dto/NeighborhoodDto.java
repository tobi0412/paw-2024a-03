package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Neighborhood;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class NeighborhoodDto {
    private String name;
    private URI self;

    public static NeighborhoodDto fromNeighborhood(Neighborhood n) {
        NeighborhoodDto dto = new NeighborhoodDto();
        dto.name = n.getName();
        return dto;
    }

    public static NeighborhoodDto fromNeighborhood(UriInfo uriInfo, Neighborhood n) {
        NeighborhoodDto dto = fromNeighborhood(n);
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/neighborhoods").path(String.valueOf(n.getId())).build();
        return dto;
    }

    public String getName() { return name; }
    public URI getSelf() { return self; }
}


