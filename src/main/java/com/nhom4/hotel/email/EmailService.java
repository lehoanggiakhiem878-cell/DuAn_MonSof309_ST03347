package com.nhom4.hotel.email;

import java.io.File;
import java.util.Properties;

import jakarta.activation.DataHandler;
import jakarta.activation.FileDataSource;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

public class EmailService {

    private static final String EMAIL = "phuhmts02625@gmail.com";
    private static final String PASSWORD = "ofno rboi aorc jfps";

    private static Session getSession() {

        Properties props = new Properties();

        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        return Session.getInstance(props, new Authenticator() {

            @Override
            protected PasswordAuthentication getPasswordAuthentication() {

                return new PasswordAuthentication(
                        EMAIL,
                        PASSWORD
                );
            }
        });
    }

    public static void send(
            String to,
            String subject,
            String html
    ) {

        try {

            MimeMessage message =
                    new MimeMessage(getSession());

            message.setFrom(
                    new InternetAddress(
                            EMAIL,
                            "Pleiades Hotel",
                            "UTF-8"
                    )
            );

            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(to)
            );

            message.setSubject(
                    subject,
                    "UTF-8"
            );

            message.setContent(
                    html,
                    "text/html;charset=UTF-8"
            );

            Transport.send(message);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void sendWithLogo(
            String to,
            String subject,
            String html,
            String logoPath
    ) {

        try {

            MimeMessage message =
                    new MimeMessage(getSession());

            message.setFrom(
                    new InternetAddress(
                            EMAIL,
                            "Pleiades Hotel",
                            "UTF-8"
                    )
            );

            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(to)
            );

            message.setSubject(
                    subject,
                    "UTF-8"
            );

            MimeMultipart multipart =
                    new MimeMultipart("related");

            MimeBodyPart htmlPart =
                    new MimeBodyPart();

            htmlPart.setContent(
                    html,
                    "text/html;charset=UTF-8"
            );

            multipart.addBodyPart(htmlPart);

            if (logoPath != null) {

                File logoFile =
                        new File(logoPath);

                if (logoFile.exists()) {

                    MimeBodyPart logoPart =
                            new MimeBodyPart();

                    FileDataSource source =
                            new FileDataSource(
                                    logoFile
                            );

                    logoPart.setDataHandler(
                            new DataHandler(source)
                    );

                    logoPart.setHeader(
                            "Content-ID",
                            "<hotelLogo>"
                    );

                    logoPart.setDisposition(
                            MimeBodyPart.INLINE
                    );

                    multipart.addBodyPart(
                            logoPart
                    );
                }
            }

            message.setContent(multipart);

            Transport.send(message);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}