package ar.edu.itba.paw.interfaces;

import org.springframework.scheduling.annotation.Async;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface EmailService {
    /**
     * Sends an HTML email message.
     *
     * @param to       recipient's email address
     * @param subject  email subject
     * @param htmlBody HTML content of the email
     */
    void sendHtmlMessage(String to, String subject, String htmlBody);

    /**
     * Sends an email message using Thymeleaf template.
     *
     * @param template Thymeleaf template name
     * @param to       recipient's email address
     * @param subject  email subject
     * @param locale   locale for the email content
     * @param params   parameters to be used in the template
     */
    void sendMessageUsingThymeleafTemplate(String template, String to, String subject, Locale locale, Map<String, Object> params);

    CompletableFuture<Void> sendOrderEmail(String to, Locale locale, Map<String, Object> params);

    CompletableFuture<Void> sendUserCancelOrderEmail(String to, Locale locale, Map<String, Object> params);


    CompletableFuture<Void> sendChefCancelOrderEmail(String to, Locale locale, Map<String, Object> params);


    CompletableFuture<Void> sendUserAcceptOrderEmail(String to, Locale locale, Map<String, Object> params);


     CompletableFuture<Void> sendUserReadyOrderEmail(String to, Locale locale, Map<String, Object> params);


     CompletableFuture<Void> sendChefBilledOrderEmail(String to, Locale locale, Map<String, Object> params);

}
