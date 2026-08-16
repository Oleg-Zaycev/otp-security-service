package com.example.otp.notification;

import jakarta.mail.Authenticator;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Properties;

@Component
public class EmailChannel implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(EmailChannel.class);

    private String username;
    private String password;
    private String from;
    private Session session;

    private Properties loadConfig() {
        try {
            Properties props = new Properties();
            props.load(EmailChannel.class.getClassLoader()
                    .getResourceAsStream("email.properties"));
            return props;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load email configuration", e);
        }
    }

    @Override
    public String name() {
        return "EMAIL";
    }

    @Override
    public void send(String destination, String code) {
        if (session == null) {
            Properties config = loadConfig();
            username = config.getProperty("email.username");
            password = config.getProperty("email.password");
            from = config.getProperty("email.from");
            session = Session.getInstance(config, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });
        }

        try {
            var msg = new jakarta.mail.internet.MimeMessage(session);
            msg.setFrom(new jakarta.mail.internet.InternetAddress(from));
            msg.setRecipients(jakarta.mail.Message.RecipientType.TO,
                    jakarta.mail.internet.InternetAddress.parse(destination));
            msg.setSubject("Your OTP code");
            msg.setText("Your OTP code is: " + code);

            jakarta.mail.Transport.send(msg);
            log.info("OTP email sent to {}", destination);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", destination, e.getMessage());
        }
    }
}
