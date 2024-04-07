package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ImageDao;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Neighborhood;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ImageDaoJdbc implements ImageDao {


    private static final RowMapper<Image> ROW_MAPPER = (rs, rowNum) -> new Image(
            rs.getLong("id_image"),
            rs.getBytes("bytes")
    );
    private final JdbcTemplate jdbcTemplate;

    private final SimpleJdbcInsert simpleJdbcInsert;
    @Autowired
    public ImageDaoJdbc(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(ds)
                .usingGeneratedKeyColumns("id_image")
                .withTableName("image");
    }

    @Override
    public int uploadImage(byte[] image) {
        try {
            Map<String, Object> fileData = new HashMap<>();
            fileData.put("bytes", image);

            return (int) simpleJdbcInsert.executeAndReturnKey(fileData);
        }catch (Exception e){
            return -1;
        }
    }

   @Override
    public byte[] getImage(int fkImage) {
        System.out.println("Quiero la imagen de id: "+fkImage);
       final List<Image> list = jdbcTemplate.query("select * from image where id_image = ?", new Object[] { fkImage }, ROW_MAPPER);
       return list.getFirst().getBytes();
    }
    /* public static File convertBytesToFile(byte[] bytes, String nombreArchivo) throws Exception {
        // Crea un archivo temporal en el directorio de sistema temporal
        File archivoTemporal = File.createTempFile(nombreArchivo, ".tmp");

        // Escribe los bytes en el archivo temporal
        try (FileOutputStream fos = new FileOutputStream(archivoTemporal)) {
            fos.write(bytes);
        }

        return archivoTemporal;
    }*/



}
