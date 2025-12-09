package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.PaymentMethod;
import ar.edu.itba.paw.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
import java.nio.charset.StandardCharsets;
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
    public static final String DELIVEREDORDER = "deliveredOrder";
    public static final String CHEFNAME = "chefName";
    public static final String USERNAME = "userName";
    public static final String ADDRESS= "address";
    @Autowired
    @Qualifier("basePath")
    private String basePath;
    private static final int MULTIPART_MODE = MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED;
    private static final String ENCODING = StandardCharsets.UTF_8.name();
    private static final String FROM = "soporte.lunchbox@gmail.com";
    @Override
    public void sendHtmlMessage(String to, String subject, String htmlBody) {
        try {
            final MimeMessage message = emailSender.createMimeMessage();
            final MimeMessageHelper helper = new MimeMessageHelper(message,MULTIPART_MODE, ENCODING);

            helper.setTo(to);
            helper.setFrom(FROM);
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

        if (params.containsKey("link")) params.put("link", basePath + params.get("link"));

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
        params.put(METHOD, messageSource.getMessage(METHOD + DOT + paymentMethod.getName(), null, locale));
        params.put(CHEFNAME, chef.getName());
        params.put(USERNAME, current.getName());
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
        params.put(METHOD, messageSource.getMessage(METHOD + DOT + paymentMethod.getName(), null, locale));
        params.put(CHEFNAME, chef.getName());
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
        params.put(METHOD, messageSource.getMessage(METHOD + DOT + paymentMethod.getName(), null, locale));
        params.put(USERNAME, current.getName());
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
        params.put(METHOD, messageSource.getMessage(METHOD + DOT + paymentMethod.getName(), null, locale));
        params.put(CHEFNAME, chef.getName());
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
        params.put(METHOD, messageSource.getMessage(METHOD + DOT + paymentMethod.getName(), null, locale));
        params.put(CHEFNAME, chef.getName());
        params.put(ADDRESS, chef.getAddress());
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
        params.put(METHOD, messageSource.getMessage(METHOD + DOT + paymentMethod.getName(), null, locale));
        params.put(USERNAME, current.getName());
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
        params.put(METHOD, messageSource.getMessage(METHOD + DOT + paymentMethod.getName(), null, locale));
        params.put(CHEFNAME, chef.getName());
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
        params.put(METHOD, messageSource.getMessage(METHOD + DOT + paymentMethod.getName(), null, locale));
        params.put(CHEFNAME, chef.getName());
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
        params.put(METHOD, messageSource.getMessage(METHOD + DOT + paymentMethod.getName(), null, locale));
        params.put(CHEFNAME, chef.getName());
        params.put(ADDRESS, chef.getAddress());
        sendMessageUsingThymeleafTemplate("userAcceptedPaymentReady", to, messageSource.getMessage(MAIL + DOT + PICKUPORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }
    @Override
    @Async
    public CompletableFuture<Void> sendUserDeliveredOrderEmail(String to, Locale locale, Chef chef, User current, String baseUrl, List<String> detailsList, int idOrder, PaymentMethod paymentMethod) {
        Map<String, Object> params = new HashMap<>();
        params.put(ORDERDETAILS, detailsList);
        params.put(BASEURL, baseUrl);
        params.put(ORDERID, idOrder);
        params.put(METHOD, messageSource.getMessage(METHOD + DOT + paymentMethod.getName(), null, locale));
        params.put(CHEFNAME, chef.getName());
        sendMessageUsingThymeleafTemplate("userDeliveredOrder", to, messageSource.getMessage(MAIL + DOT + DELIVEREDORDER, null, locale), locale, params);
        return CompletableFuture.completedFuture(null);
    }
    @Override
    @Async
    public void sendPasswordResetEmail(String to, String token, Locale locale) {
        Map<String, Object> params = new HashMap<>();
        // El método sendMessageUsingThymeleafTemplate automáticamente agrega basePath al "link"
        params.put("link", "/#/reset-password?token=" + token);
        sendMessageUsingThymeleafTemplate("passwordReset", to, "Password Reset", locale, params);
    }
}
