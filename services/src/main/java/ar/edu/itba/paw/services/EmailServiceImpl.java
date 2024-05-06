package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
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
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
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

    public void sendMessageUsingThymeleafTemplate(String template, String to, String subject, Locale locale, Map<String, Object> params) {
        final Context thymeleafContext = new Context(locale);
        final String baseUrl = environment.getProperty("email.base_url");

        if (params.containsKey("link")) params.put("link", baseUrl + params.get("link"));

        thymeleafContext.setVariables(params);
        final String htmlBody = thymeleafTemplateEngine.process(template, thymeleafContext);
        sendHtmlMessage(to, subject, htmlBody);
    }

    @Async
    public CompletableFuture<Void> sendOrderEmail(String to, Locale locale, Map<String, Object> params) {
        sendMessageUsingThymeleafTemplate("orderToChef", to, "Nuevo pedido de LunchBox", locale, params);
        return CompletableFuture.completedFuture(null);
    }

}