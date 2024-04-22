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
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Service
@PropertySource("classpath:email.properties")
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

            LOGGER.info("Sent email to {} with body length {} and subject {}", to, htmlBody.length(), subject);
        } catch (MessagingException e) {
            LOGGER.error("Failed to send email to {} with subject {}", to, subject, e);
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

    public void sendCompanyEmail(Locale locale, Map<String, Object> params) {
        sendMessageUsingThymeleafTemplate("CompanyTemplate", "groupbysharing@gmail.com", "Solicitud de creación de " + params.get("name"), locale, params);
    }

    public void sendOrderEmail(String to, Locale locale, Map<String, Object> params) {
        sendMessageUsingThymeleafTemplate("OrderTemplate", to, "Solicitud de creación de " + params.get("name"), locale, params);
    }

}