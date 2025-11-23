package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.models.User;
import org.springframework.scheduling.annotation.Async;

import java.util.List;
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

    CompletableFuture<Void> sendOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);

    CompletableFuture<Void> sendUserCancelOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);


    CompletableFuture<Void> sendChefCancelOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);


    CompletableFuture<Void> sendUserAcceptOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);


     CompletableFuture<Void> sendUserReadyOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);


     CompletableFuture<Void> sendChefBilledOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);

     CompletableFuture<Void> sendUserRejectedPaymentEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);

     CompletableFuture<Void> sendUserAcceptedPaymentEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);

     CompletableFuture<Void> sendUserAcceptedPaymentReadyEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);

    CompletableFuture<Void> sendUserDeliveredOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);

    void sendPasswordResetEmail(String to, String token, Locale locale);
}
