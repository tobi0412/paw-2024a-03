package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Neighborhood;

import javax.ws.rs.core.UriInfo;
import java.net.URI;

public class NeighborhoodDto {
    private int id;
    private String name;
    private Integer count;
    private URI self;

    public static NeighborhoodDto fromNeighborhood(Neighborhood n) {
        NeighborhoodDto dto = new NeighborhoodDto();
        dto.id = n.getId();
        dto.name = n.getName();
        dto.count = n.getCant();
        return dto;
    }

    public static NeighborhoodDto fromNeighborhood(UriInfo uriInfo, Neighborhood n) {
        NeighborhoodDto dto = fromNeighborhood(n);
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/neighborhoods").path(String.valueOf(dto.id)).build();
        return dto;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Integer getCount() { return count; }
    public URI getSelf() { return self; }
}


