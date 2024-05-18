package ar.edu.itba.paw.models;

import javax.persistence.*;

@Entity
@Table(name="neighborhood")
public class Neighborhood {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "neighborhood_id_seq")
    @Column(name="id_neighborhood", nullable = false)
    @SequenceGenerator(sequenceName = "neighborhood_id_seq", name = "neighborhood_id_seq", allocationSize = 1)
    private int idNeighborhood;

    @Column(name="name", nullable = false)
    private String name;
    private int cant;

    public Neighborhood(int idNeighborhood, String name, int cant) {
        this.idNeighborhood = idNeighborhood;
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
}
