package com.giantwheel.api.integration;

import com.giantwheel.api.modules.notification.service.EmailService;

import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;

class EmailServiceIT {

    @Test
    void sendTestEmail() {

        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();

        mailSender.setHost("127.0.0.1");
        mailSender.setPort(1025);

        EmailService emailService = new EmailService(
                mailSender,
                "no-reply@giantwheel.test"
        );

        emailService.sendEmail(
                "siddhesh@example.com",
                "Giant Wheel - Email Service Test",
                """
                Hello Siddhesh,

                Your Giant Wheel email service is working.

                Welcome to Giant Wheel!

                Regards,
                Giant Wheel Team
                """
        );
    }
}