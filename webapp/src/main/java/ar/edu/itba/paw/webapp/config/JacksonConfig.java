package ar.edu.itba.paw.webapp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Component;

import javax.ws.rs.ext.ContextResolver;
import javax.ws.rs.ext.Provider;

/**
 * Configuración de Jackson para serializar fechas en formato ISO 8601.
 * Esta clase asegura que LocalDateTime se serialice como strings ISO 8601
 * (AAAA-MM-DDThh:mm:ss) en lugar de arrays de componentes.
 */
@Provider
@Component
public class JacksonConfig implements ContextResolver<ObjectMapper> {

    private final ObjectMapper objectMapper;

    public JacksonConfig() {
        objectMapper = new ObjectMapper();
        // Registrar módulo JSR310 para soporte de java.time.*
        objectMapper.registerModule(new JavaTimeModule());
        // Deshabilitar serialización como timestamps para usar formato ISO 8601
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public ObjectMapper getContext(Class<?> type) {
        return objectMapper;
    }
}

