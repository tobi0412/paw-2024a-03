package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ImageDao;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.sql.DataSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ImageDaoJPA implements ImageDao {

    @PersistenceContext
    private EntityManager em;
    @Override
    public int uploadImage(byte[] image) {
        try {
            Image im = new Image(image);
            em.persist(im);
            em.flush();
            return im.getIdImage();
        } catch (Exception e) {
            // hay q hacer un log
            e.printStackTrace();
            return -1;
        }
    }

   @Override
    public byte[] getImage(int fkImage) {
       TypedQuery<Image> query = em.createQuery("from Image where id = :id_image", Image.class);
       query.setParameter("id_image", fkImage);
       return query.getResultList().get(0).getBytes();
    }
}
