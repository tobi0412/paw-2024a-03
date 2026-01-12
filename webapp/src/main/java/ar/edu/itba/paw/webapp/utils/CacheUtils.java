package ar.edu.itba.paw.webapp.utils;

import javax.ws.rs.core.CacheControl;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

public final class CacheUtils {

    public static <T> String buildEtagForList(List<T> items, Comparator<T> comparator, String etagPrefix) {
        List<T> sorted = items.stream().sorted(comparator).collect(Collectors.toList());
        String serialized = serializeListUsingHashCode(sorted, comparator);
        return generateEtagHash(etagPrefix + serialized);
    }

    public static CacheControl createCacheControl(int maxAge, boolean mustRevalidate, boolean isPrivate , boolean noCache, boolean noStore) {
        CacheControl cacheControl = new CacheControl();
        cacheControl.setMaxAge(maxAge);
        cacheControl.setMustRevalidate(mustRevalidate);
        cacheControl.setPrivate(isPrivate);
        cacheControl.setNoCache(noCache);
        cacheControl.setNoStore(noStore);
        return cacheControl;
    }

    public static <T> String buildEtagForObject(T item, String etagPrefix) {
        String serialized = String.valueOf(item.hashCode());
        return generateEtagHash(etagPrefix + serialized);
    }

    public static String generateEtagHash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error generating ETag", e);
        }
    }

    /**
     * Genera un ETag hash directamente desde un array de bytes.
     * Útil para generar ETags consistentes basados en el contenido binario.
     * 
     * @param bytes Array de bytes del contenido
     * @param prefix Prefijo para el ETag (ej: "|images|")
     * @return String con el hash MD5 en formato hexadecimal
     */
    public static String generateEtagFromBytes(byte[] bytes, String prefix) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            if (prefix != null && !prefix.isEmpty()) {
                md.update(prefix.getBytes(StandardCharsets.UTF_8));
            }
            md.update(bytes);
            byte[] digest = md.digest();
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error generating ETag from bytes", e);
        }
    }

    public static <T> String serializeListUsingHashCode(List<T> list, Comparator<T> comparator) {
        list.sort(comparator);
        StringBuilder builder = new StringBuilder();
        for (T element : list) {
            builder.append(element.hashCode()).append(";");
        }
        return builder.toString();
    }

    // Método mejorado que usa IDs directamente para ETags estables
    public static <T> String buildEtagForListUsingIds(List<T> items, 
                                                      ToIntFunction<T> idExtractor,
                                                      String etagPrefix) {
        // Ordenar por ID para garantizar orden consistente
        List<T> sorted = items.stream()
                .sorted(Comparator.comparingInt(idExtractor))
                .collect(Collectors.toList());
        
        // Construir string con IDs ordenados
        StringBuilder serialized = new StringBuilder();
        for (T item : sorted) {
            serialized.append(idExtractor.applyAsInt(item)).append(";");
        }
        
        return generateEtagHash(etagPrefix + serialized.toString());
    }

    /**
     * Crea un string de Cache-Control header para cache no condicional.
     * Útil para recursos estáticos con cache busting o recursos con IDs únicos.
     * 
     * @param maxAge Tiempo de cache en segundos
     * @param isPrivate Si es true, agrega "private", si es false agrega "public"
     * @return String con el valor del header Cache-Control
     */
    public static String createCacheControlHeader(int maxAge, boolean isPrivate) {
        StringBuilder header = new StringBuilder();
        header.append(isPrivate ? "private" : "public");
        header.append(", max-age=").append(maxAge);
        return header.toString();
    }

    /**
     * Evalúa precondiciones HTTP (ETag) y retorna 304 Not Modified si el recurso no ha cambiado.
     * Si el recurso ha cambiado, retorna null para que se construya la respuesta completa.
     * 
     * @param request Request HTTP para evaluar precondiciones
     * @param etagValue Valor del ETag generado
     * @param cacheControl CacheControl para la respuesta 304
     * @return Response con 304 si no ha cambiado, null si debe construirse la respuesta completa
     */
    public static Response evaluatePreconditions(Request request, String etagValue, CacheControl cacheControl) {
        EntityTag etag = new EntityTag(etagValue);
        Response.ResponseBuilder rb = request.evaluatePreconditions(etag);
        if (rb != null) {
            return rb.tag(etag)
                    .cacheControl(cacheControl)
                    .build();
        }
        return null;
    }

    /**
     * Construye una respuesta con ETag y Cache-Control headers.
     * 
     * @param responseBuilder ResponseBuilder con el contenido de la respuesta
     * @param etagValue Valor del ETag
     * @param cacheControl CacheControl para la respuesta
     * @return Response construida con headers de cache
     */
    public static Response buildCachedResponse(Response.ResponseBuilder responseBuilder, String etagValue, CacheControl cacheControl) {
        EntityTag etag = new EntityTag(etagValue);
        return responseBuilder
                .tag(etag)
                .cacheControl(cacheControl)
                .build();
    }

}
