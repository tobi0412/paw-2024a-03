package ar.edu.itba.paw.webapp.config;

import org.hibernate.validator.spi.resourceloading.ResourceBundleLocator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Collections;
import java.util.Locale;
import java.util.ResourceBundle;

public class SpringMessageSourceResourceBundleLocator implements ResourceBundleLocator {

    private static final Logger log = LoggerFactory.getLogger(SpringMessageSourceResourceBundleLocator.class);
    
    private final MessageSource messageSource;

    public SpringMessageSourceResourceBundleLocator(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @Override
    public ResourceBundle getResourceBundle(Locale locale) {
        Locale requestLocale = LocaleContextHolder.getLocale();
        Locale finalLocale;
        
        if (requestLocale != null) {
            finalLocale = requestLocale;
            log.debug("Using locale from LocaleContextHolder: {}", finalLocale);
        } else {
            finalLocale = locale != null ? locale : Locale.ENGLISH;
            log.debug("LocaleContextHolder has no locale, using parameter locale: {}", finalLocale);
        }
        
        return new MessageSourceResourceBundle(messageSource, finalLocale);
    }

    private static class MessageSourceResourceBundle extends ResourceBundle {
        private final MessageSource messageSource;
        private final Locale locale;

        public MessageSourceResourceBundle(MessageSource messageSource, Locale locale) {
            this.messageSource = messageSource;
            this.locale = locale != null ? locale : Locale.ENGLISH;
        }

        @Override
        protected Object handleGetObject(String key) {
            try {
                String message = messageSource.getMessage(key, null, locale);
                if (message != null && !message.equals(key)) {
                    log.debug("Translated key '{}' to '{}' for locale {}", key, message, locale);
                    return message;
                }
                log.debug("Key '{}' not found in messages for locale {}, returning null", key, locale);
                return null;
            } catch (Exception e) {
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
            return Collections.emptyEnumeration();
        }
    }
}
