package com.example.llmreportservice.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String senderMail;

    public void sendReport(byte[] csv,List<String> emailIDs){
        try{
            for (String emailID : emailIDs) {
                MimeMessage message = javaMailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                helper.setFrom(senderMail);
                helper.setTo(emailID);
                helper.setSubject("User Usage Report");
                helper.setText("Please find the attached User Usage Report.");
                helper.addAttachment("UserUsageReport.csv", new ByteArrayResource(csv));

                javaMailSender.send(message);
            }
            System.out.println("Mail sent successfully");
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
}
