package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ImageDao;
import ar.edu.itba.paw.models.Image;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.io.File;
import java.io.FileOutputStream;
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
    public int uploadImage(File image) {
        try {
            Map<String, Object> fileData = new HashMap<>();
            fileData.put("bytes", convertImageToBytes(image));

            return (int) simpleJdbcInsert.executeAndReturnKey(fileData);
        }catch (Exception e){
            return -1;
        }
    }

    private static byte[] convertImageToBytes(File file) throws Exception {

        Path path = file.toPath();
        return Files.readAllBytes(path);
    }

   @Override
    public File getImage(int fkImage) {

        return new File("ddd");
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
