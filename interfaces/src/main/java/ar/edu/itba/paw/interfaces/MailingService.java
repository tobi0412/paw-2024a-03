package ar.edu.itba.paw.interfaces;

import jakarta.mail.MessagingException;

public interface MailingService {

    void sendMail(String to, String subject, String body) throws MessagingException;
}