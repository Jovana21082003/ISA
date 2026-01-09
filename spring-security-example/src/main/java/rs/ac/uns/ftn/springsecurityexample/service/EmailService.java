package rs.ac.uns.ftn.springsecurityexample.service;

public interface EmailService {
    void sendActivationEmail(String to, String firstName, String activationLink);
}
