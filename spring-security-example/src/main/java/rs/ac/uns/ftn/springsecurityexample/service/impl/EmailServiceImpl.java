package rs.ac.uns.ftn.springsecurityexample.service.impl;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.springsecurityexample.service.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendActivationEmail(String to, String firstName, String activationLink) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject("Aktivacija naloga – Youtubic");
        msg.setText(
                "Zdravo, " + firstName + "!\n\n" +
                        "Da bi aktivirao/la nalog klikni na link:\n" +
                        activationLink + "\n\n" +
                        "Ako nisi ti pravio/la nalog, ignoriši poruku."
        );
        mailSender.send(msg);
    }
}
