package com.mycompany.maets.servico;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

/**
 * Envio de e-mail via SMTP (Jakarta Mail, fornecido pelo GlassFish).
 * Configure REMETENTE e SENHA_APP. No Gmail, use uma "senha de app"
 * (Conta Google > Seguranca > Verificacao em duas etapas > Senhas de app).
 */
public class EmailServico {

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORTA = "587";
    private static final String REMETENTE = "seu.email@gmail.com";
    private static final String SENHA_APP = "sua-senha-de-app";

    public static void enviar(String destino, String assunto, String corpoHtml) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORTA);

        Session sessao = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(REMETENTE, SENHA_APP);
            }
        });

        Message msg = new MimeMessage(sessao);
        msg.setFrom(new InternetAddress(REMETENTE));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destino));
        msg.setSubject(assunto);
        msg.setContent(corpoHtml, "text/html; charset=UTF-8");
        Transport.send(msg);
    }
}
