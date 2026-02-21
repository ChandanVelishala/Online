package com.healthcare.service;

import com.healthcare.model.OnboardingToken;
import com.healthcare.model.User;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetupTest;
import javax.mail.internet.MimeMessage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.mail.host=localhost",
        "spring.mail.port=3025",
        "spring.mail.username=",
        "spring.mail.password=",
        "spring.mail.properties.mail.smtp.auth=false",
        "spring.mail.properties.mail.smtp.starttls.enable=false",
        "spring.mail.properties.mail.smtp.starttls.required=false"
})
public class EmailIntegrationTest {

    private static GreenMail greenMail;

    @Autowired
    private EmailService emailService;

    @BeforeAll
    static void setup() {
        greenMail = new GreenMail(ServerSetupTest.SMTP);
        greenMail.start();
    }

    @AfterAll
    static void teardown() {
        greenMail.stop();
    }

    @Test
    void sendOnboardingEmail_sends_to_smtp() throws Exception {
        User user = new User();
        user.setEmail("to@example.com");
        user.setUsername("doc");
        OnboardingToken token = new OnboardingToken();
        token.setToken("tok123");

        emailService.sendOnboardingEmail(user, "DOC-1111", token, "TempPass!234");

        MimeMessage[] receivedMessages = greenMail.getReceivedMessages();
        assertEquals(1, receivedMessages.length);
        assertEquals("to@example.com", receivedMessages[0].getAllRecipients()[0].toString());
    }
}
