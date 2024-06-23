package ar.edu.itba.paw.models;

import javax.persistence.*;

@Entity
@Table(name="neighborhood")
public class Neighborhood {



    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "neighborhood_id_neighborhood_seq")
    @Column(name="id_neighborhood", nullable = false)
    @SequenceGenerator(sequenceName = "neighborhood_id_neighborhood_seq", name = "neighborhood_id_neighborhood_seq", allocationSize = 1)
    private int idNeighborhood;

    @Column(name="name", nullable = false)
    private String name;

    @Transient
    private int cant;

    public Neighborhood( String name, int cant) {
        this.name = name;
        this.cant = cant;
    }

    public Neighborhood() {
        //Just for hibernate
    }

    public int getId() {
        return idNeighborhood;
    }

    public String getName() {
        return name;
    }

    public int getCant() {
        return cant;
    }

    public void setCant(int cant) {
        this.cant = cant;
    }
    public void setIdNeighborhood(int idNeighborhood) {
        this.idNeighborhood = idNeighborhood;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static class Builder {
        private int idNeighborhood;
        private String name;

        public Builder(String name) {
            this.name = name;
        }

        public Builder neighborhoodId(int idNeighborhood) {
            this.idNeighborhood = idNeighborhood;
            return this;
        }


        public Neighborhood build() {
            Neighborhood neighborhood = new Neighborhood();
            neighborhood.idNeighborhood = idNeighborhood;
            neighborhood.name = name;
            return neighborhood;
        }
    }
}
