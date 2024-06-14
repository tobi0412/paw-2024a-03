package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
public class EmailServiceImpl implements EmailService {

    private final static Logger LOGGER = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Autowired
    private JavaMailSender emailSender;

    @Autowired
    private TemplateEngine thymeleafTemplateEngine;

    @Autowired
    private Environment environment;

    @Autowired
    private MessageSource messageSource;

    private static final String MAIL = "mail";
    private static final String DOT = ".";
    public static final String THANKS = "thanks";
    public static final String UTHANKS = "uthanks";
    public static final String DETAILS = "details";
    public static final String PAID = "paid";
    public static final String GO = "go";
    public static final String ORDER = "order";
    public static final String CCANCEL = "ccancel";
    public static final String UCANCEL = "ucancel";
    public static final String ACCEPTED = "accepted";
    public static final String REJECTED = "rejected";
    public static final String ACCEPTEDP = "acceptedp";
    public static final String ACCEPTEDPR = "acceptedpr";
    public static final String READY = "ready";
    public static final String ORDERDETAILS = "orderDetails";
    public static final String BASEURL = "baseUrl";
    public static final String ORDERID = "orderId";
    public static final String METHOD = "method";
    public static final String NEWORDER = "newOrder";
    public static final String UCANCELORDER = "ucancelOrder";
    public static final String CCANCELORDER = "ccancelOrder";
    public static final String ACCEPTORDER = "acceptOrder";
    public static final String PICKUPORDER = "pickupOrder";
    public static final String PAIDORDER = "paidOrder";
    public static final String APAIDORDER = "apaidOrder";
    public static final String CPAIDORDER = "cpaidOrder";

    @Override
    public void sendHtmlMessage(String to, String subject, String htmlBody) {
        try {
            final MimeMessage message = emailSender.createMimeMessage();
            final MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");

            helper.setTo(to);
            helper.setFrom(Objects.requireNonNull(environment.getProperty("mail.username")));
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            emailSender.send(message);

            LOGGER.atDebug().setMessage("Sent email to {} with body length {} and subject {}").addArgument(to).addArgument(htmlBody.length()).addArgument(subject).log();
        } catch (MessagingException e) {
            LOGGER.atError().setMessage("Failed to send email to {} with subject {}").addArgument(to).addArgument(subject).log();
        }
    }
    @Override
    public void sendMessageUsingThymeleafTemplate(String template, String to, String subject, Locale locale, Map<String, Object> params) {
        final Context thymeleafContext = new Context(locale);
        final String baseUrl = environment.getProperty("email.base_url");

        if (params.containsKey("link")) params.put("link", baseUrl + params.get("link"));

        thymeleafContext.setVariables(params);
        final String htmlBody = thymeleafTemplateEngine.process(template, thymeleafContext);
        sendHtmlMessage(to, subject, htmlBody);
    }
    @Override
    @Async
    public CompletableFuture<Void> sendOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod) {
        Map<String, Object> params = new HashMap<>();
        params.put(ORDERDETAILS, detailsList);
        params.put(BASEURL, baseUrl);
        params.put(ORDERID, idOrder);
        params.put(METHOD, messageSource.getMessage(MAIL + DOT + paymentMethod.getName(), null, locale));
        params.put(THANKS, messageSource.getMessage(MAIL + DOT + THANKS, null, locale));
        params.put(DETAILS, messageSource.getMessage(MAIL + DOT + DETAILS, null, locale));
        params.put(GO, messageSource.getMessage(MAIL + DOT + GO, null, locale));
        params.put(ORDER, messageSource.getMessage(MAIL + DOT + ORDER,new Object[]{chef.getName(),current.getName()}, locale));

        sendMessageUsingThymeleafTemplate("orderToChef", to, messageSource.getMessage(MAIL + DOT + NEWORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }
    @Override
    @Async
    public CompletableFuture<Void> sendUserCancelOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod) {
        Map<String, Object> params = new HashMap<>();
        params.put(ORDERDETAILS, detailsList);
        params.put(BASEURL, baseUrl);
        params.put(ORDERID, idOrder);
        params.put(METHOD, messageSource.getMessage(MAIL + DOT + paymentMethod.getName(), null, locale));
        params.put(DETAILS, messageSource.getMessage(MAIL + DOT + DETAILS, null, locale));
        params.put(GO, messageSource.getMessage(MAIL + DOT + GO, null, locale));
        params.put(UTHANKS, messageSource.getMessage(MAIL + DOT + UTHANKS, null, locale));
        params.put(UCANCEL, messageSource.getMessage(MAIL + DOT + UCANCEL, new Object[]{chef.getName()}, locale));
        sendMessageUsingThymeleafTemplate("userCancelOrder", to, messageSource.getMessage(MAIL + DOT + UCANCELORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }
    @Override
    @Async
    public CompletableFuture<Void> sendChefCancelOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod) {
        Map<String, Object> params = new HashMap<>();
        params.put(ORDERDETAILS, detailsList);
        params.put(BASEURL, baseUrl);
        params.put(ORDERID, idOrder);
        params.put(METHOD, messageSource.getMessage(MAIL + DOT + paymentMethod.getName(), null, locale));
        params.put(THANKS, messageSource.getMessage(MAIL + DOT + THANKS, null, locale));
        params.put(DETAILS, messageSource.getMessage(MAIL + DOT + DETAILS, null, locale));
        params.put(GO, messageSource.getMessage(MAIL + DOT + GO, null, locale));
        params.put(CCANCEL, messageSource.getMessage(MAIL + DOT + CCANCEL, new Object[]{current.getName()}, locale));

        sendMessageUsingThymeleafTemplate("chefCancelOrder", to, messageSource.getMessage(MAIL + DOT + CCANCELORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }
    @Override
    @Async
    public CompletableFuture<Void> sendUserAcceptOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod) {
        Map<String, Object> params = new HashMap<>();
        params.put(ORDERDETAILS, detailsList);
        params.put(BASEURL, baseUrl);
        params.put(ORDERID, idOrder);
        params.put(METHOD, messageSource.getMessage(MAIL + DOT + paymentMethod.getName(), null, locale));
        params.put(DETAILS, messageSource.getMessage(MAIL + DOT + DETAILS, null, locale));
        params.put(GO, messageSource.getMessage(MAIL + DOT + GO, null, locale));
        params.put(UTHANKS, messageSource.getMessage(MAIL + DOT + UTHANKS, null, locale));
        params.put(ACCEPTED, messageSource.getMessage(MAIL + DOT + ACCEPTED, new Object[]{chef.getName()}, locale));
        sendMessageUsingThymeleafTemplate("userAcceptOrder", to, messageSource.getMessage(MAIL + DOT + ACCEPTORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }
    @Override
    @Async
    public CompletableFuture<Void> sendUserReadyOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod) {
        Map<String, Object> params = new HashMap<>();
        params.put(ORDERDETAILS, detailsList);
        params.put(BASEURL, baseUrl);
        params.put(ORDERID, idOrder);
        params.put(METHOD, messageSource.getMessage(MAIL + DOT + paymentMethod.getName(), null, locale));
        params.put(DETAILS, messageSource.getMessage(MAIL + DOT + DETAILS, null, locale));
        params.put(GO, messageSource.getMessage(MAIL + DOT + GO, null, locale));
        params.put(UTHANKS, messageSource.getMessage(MAIL + DOT + UTHANKS, null, locale));
        params.put(READY, messageSource.getMessage(MAIL + DOT + READY, new Object[]{chef.getName(), chef.getAddress()}, locale));
        sendMessageUsingThymeleafTemplate("userReadyOrder", to, messageSource.getMessage(MAIL + DOT + PICKUPORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }
    @Override
    @Async
    public CompletableFuture<Void> sendChefBilledOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod) {
        Map<String, Object> params = new HashMap<>();
        params.put(ORDERDETAILS, detailsList);
        params.put(BASEURL, baseUrl);
        params.put(ORDERID, idOrder);
        params.put(METHOD, messageSource.getMessage(MAIL + DOT + paymentMethod.getName(), null, locale));
        params.put(THANKS, messageSource.getMessage(MAIL + DOT + THANKS, null, locale));
        params.put(DETAILS, messageSource.getMessage(MAIL + DOT + DETAILS, null, locale));
        params.put(PAID, messageSource.getMessage(MAIL + DOT + PAID, new Object[]{current.getName()}, locale));
        params.put(GO, messageSource.getMessage(MAIL + DOT + GO, null, locale));
        sendMessageUsingThymeleafTemplate("chefBilledOrder", to, messageSource.getMessage(MAIL + DOT + PAIDORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }
    @Override
    @Async
    public CompletableFuture<Void> sendUserRejectedPaymentEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod) {
        Map<String, Object> params = new HashMap<>();
        params.put(ORDERDETAILS, detailsList);
        params.put(BASEURL, baseUrl);
        params.put(ORDERID, idOrder);
        params.put(METHOD, messageSource.getMessage(MAIL + DOT + paymentMethod.getName(), null, locale));
        params.put(DETAILS, messageSource.getMessage(MAIL + DOT + DETAILS, null, locale));
        params.put(GO, messageSource.getMessage(MAIL + DOT + GO, null, locale));
        params.put(UTHANKS, messageSource.getMessage(MAIL + DOT + UTHANKS, null, locale));
        params.put(REJECTED, messageSource.getMessage(MAIL + DOT + REJECTED, new Object[]{chef.getName()}, locale));
        sendMessageUsingThymeleafTemplate("userRejectedPayment", to, messageSource.getMessage(MAIL + DOT + CPAIDORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }
    @Override
    @Async
    public CompletableFuture<Void> sendUserAcceptedPaymentEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod) {
        Map<String, Object> params = new HashMap<>();
        params.put(ORDERDETAILS, detailsList);
        params.put(BASEURL, baseUrl);
        params.put(ORDERID, idOrder);
        params.put(METHOD, messageSource.getMessage(MAIL + DOT + paymentMethod.getName(), null, locale));
        params.put(DETAILS, messageSource.getMessage(MAIL + DOT + DETAILS, null, locale));
        params.put(GO, messageSource.getMessage(MAIL + DOT + GO, null, locale));
        params.put(UTHANKS, messageSource.getMessage(MAIL + DOT + UTHANKS, null, locale));
        params.put(ACCEPTEDP, messageSource.getMessage(MAIL + DOT + ACCEPTEDP, new Object[]{chef.getName()}, locale));
        sendMessageUsingThymeleafTemplate("userAcceptedPayment", to, messageSource.getMessage(MAIL + DOT + APAIDORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }
    @Override
    @Async
    public CompletableFuture<Void> sendUserAcceptedPaymentReadyEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod) {
        Map<String, Object> params = new HashMap<>();
        params.put(ORDERDETAILS, detailsList);
        params.put(BASEURL, baseUrl);
        params.put(ORDERID, idOrder);
        params.put(METHOD, messageSource.getMessage(MAIL + DOT + paymentMethod.getName(), null, locale));
        params.put(DETAILS, messageSource.getMessage(MAIL + DOT + DETAILS, null, locale));
        params.put(GO, messageSource.getMessage(MAIL + DOT + GO, null, locale));
        params.put(UTHANKS, messageSource.getMessage(MAIL + DOT + UTHANKS, null, locale));
        params.put(ACCEPTEDPR, messageSource.getMessage(MAIL + DOT + ACCEPTEDPR, new Object[]{chef.getName(),chef.getAddress()}, locale));
        sendMessageUsingThymeleafTemplate("userAcceptedPaymentReady", to, messageSource.getMessage(MAIL + DOT + PICKUPORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }

}