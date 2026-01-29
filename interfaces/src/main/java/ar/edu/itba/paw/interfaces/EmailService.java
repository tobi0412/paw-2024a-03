package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.models.User;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface EmailService {

    void sendHtmlMessage(String to, String subject, String htmlBody);

    void sendMessageUsingThymeleafTemplate(String template, String to, String subject, Locale locale, Map<String, Object> params);

    CompletableFuture<Void> sendOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);

    CompletableFuture<Void> sendUserCancelOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);


    CompletableFuture<Void> sendChefCancelOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);


    CompletableFuture<Void> sendUserAcceptOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);


     CompletableFuture<Void> sendUserReadyOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);


     CompletableFuture<Void> sendChefBilledOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);

     CompletableFuture<Void> sendUserRejectedPaymentEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);

    CompletableFuture<Void> sendUserDeliveredOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod);

    void sendPasswordResetEmail(String to, String token, Locale locale);
}
