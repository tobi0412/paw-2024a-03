package ar.edu.itba.paw.webapp.utils;

import javax.ws.rs.core.CacheControl;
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


}
