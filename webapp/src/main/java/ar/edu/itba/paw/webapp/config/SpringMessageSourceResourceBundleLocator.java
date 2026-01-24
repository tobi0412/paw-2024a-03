package ar.edu.itba.paw.webapp.config;

import org.hibernate.validator.spi.resourceloading.ResourceBundleLocator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * ResourceBundleLocator que usa el MessageSource de Spring para internacionalizar
 * los mensajes de validación de Hibernate Validator.
 */
public class SpringMessageSourceResourceBundleLocator implements ResourceBundleLocator {

    private static final Logger log = LoggerFactory.getLogger(SpringMessageSourceResourceBundleLocator.class);
    
    private final MessageSource messageSource;

    public SpringMessageSourceResourceBundleLocator(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @Override
    public ResourceBundle getResourceBundle(Locale locale) {
        // Siempre usar el locale de LocaleContextHolder si está disponible (establecido por LocaleFilter)
        // Esto asegura que usamos el locale de la petición HTTP, no el del sistema o el pasado como parámetro
        Locale requestLocale = LocaleContextHolder.getLocale();
        Locale finalLocale;
        
        if (requestLocale != null) {
            // Usar el locale de la petición HTTP (establecido por LocaleFilter desde Accept-Language header)
            finalLocale = requestLocale;
            log.debug("Using locale from LocaleContextHolder: {}", finalLocale);
        } else {
            // Fallback al locale pasado como parámetro solo si LocaleContextHolder no tiene uno
            finalLocale = locale != null ? locale : Locale.ENGLISH;
            log.debug("LocaleContextHolder has no locale, using parameter locale: {}", finalLocale);
        }
        
        return new MessageSourceResourceBundle(messageSource, finalLocale);
    }

    /**
     * ResourceBundle que delega en MessageSource de Spring
     */
    private static class MessageSourceResourceBundle extends ResourceBundle {
        private final MessageSource messageSource;
        private final Locale locale;

        public MessageSourceResourceBundle(MessageSource messageSource, Locale locale) {
            this.messageSource = messageSource;
            // Usar el locale pasado, que ya debería ser el correcto de LocaleContextHolder
            this.locale = locale != null ? locale : Locale.ENGLISH;
        }

        @Override
        protected Object handleGetObject(String key) {
            try {
                String message = messageSource.getMessage(key, null, locale);
                // Si el mensaje es igual a la clave, significa que no se encontró la traducción
                // Retornar null para que Hibernate Validator use el mensaje por defecto
                if (message != null && !message.equals(key)) {
                    log.debug("Translated key '{}' to '{}' for locale {}", key, message, locale);
                    return message;
                }
                log.debug("Key '{}' not found in messages for locale {}, returning null", key, locale);
                return null;
            } catch (Exception e) {
                // Si no se encuentra la clave, retornar null para que Hibernate Validator use el mensaje por defecto
                log.debug("Exception translating key '{}' for locale {}: {}", key, locale, e.getMessage());
                return null;
            }
        }

        @Override
        public boolean containsKey(String key) {
            try {
                String message = messageSource.getMessage(key, null, locale);
                return message != null && !message.equals(key);
            } catch (Exception e) {
                return false;
            }
        }

        @Override
        public java.util.Enumeration<String> getKeys() {
            // No implementado - no es necesario para Hibernate Validator
            return java.util.Collections.emptyEnumeration();
        }
    }
}
