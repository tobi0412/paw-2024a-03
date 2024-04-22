package ar.edu.itba.paw.interfaces;

import java.util.Locale;
import java.util.Map;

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

    void sendCompanyEmail( Locale locale, Map<String, Object> params);

    void sendOrderEmail(String to, Locale locale, Map<String, Object> params);
}
