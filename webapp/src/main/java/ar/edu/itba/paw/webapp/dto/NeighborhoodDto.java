package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Neighborhood;

public class NeighborhoodDto {
    private int id;
    private String name;
    private Integer count;
    private String self;

    public static NeighborhoodDto fromNeighborhood(Neighborhood n) {
        NeighborhoodDto dto = new NeighborhoodDto();
        dto.id = n.getId();
        dto.name = n.getName();
        dto.count = n.getCant();
        dto.self = "/api/neighborhoods/" + dto.id;
        return dto;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Integer getCount() { return count; }
    public String getSelf() { return self; }
}


