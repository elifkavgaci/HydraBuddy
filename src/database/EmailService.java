package database;

import java.security.SecureRandom;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailService {

    private static final String FROM_EMAIL = "hydrabuddy0@gmail.com";
    private static final String APP_PASSWORD = "iucfkzoustjwshro";

    //generate random code for verification
    public static String generateCode() {
        SecureRandom random = new SecureRandom();
        return String.valueOf(100000 + random.nextInt(900000));
    }

    public static void sendVerificationCode(String toEmail, String code) throws MessagingException {
        Properties props = new Properties();

        //using gmail smtp
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");

        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(FROM_EMAIL));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        //how message will look on the mail inbox
        message.setSubject("Verification Code For HydraBuddy DesktopApp");
        message.setText("Welcome! Here is your verification code: " + code);

        Transport.send(message);
    }
}