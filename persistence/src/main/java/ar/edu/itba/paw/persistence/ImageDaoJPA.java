package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ImageDao;
import ar.edu.itba.paw.models.Image;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;

@Repository
public class ImageDaoJPA implements ImageDao {

    @PersistenceContext
    private EntityManager em;
    @Override
    public int uploadImage(byte[] image) {

            Image im = new Image(image);
            em.persist(im);
            return im.getIdImage();
    }

   @Override
    public byte[] getImage(int fkImage) {
       TypedQuery<Image> query = em.createQuery("from Image where id = :idImage", Image.class);
       query.setParameter("idImage", fkImage);
       return query.getResultList().get(0).getBytes();
    }
}
