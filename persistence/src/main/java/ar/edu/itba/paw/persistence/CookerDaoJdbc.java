package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.CookerDao;

import javax.sql.DataSource;

public class CookerDaoJdbc extends UserDaoJdbc implements CookerDao {
    public CookerDaoJdbc(DataSource ds) {
        super(ds);
    }
}
