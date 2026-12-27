package com.literandltx.jwtoauthdemo.email.adapter;

import com.literandltx.jwtoauthdemo.email.EmailMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Local development only: the log contains secret links. */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.mail.provider", havingValue = "log", matchIfMissing = true)
public class LogEmailSender implements EmailSender {

    @Override
    public void send(EmailMessage message) {
        log.info("MOCK EMAIL to={} subject={}\n{}", message.to(), message.subject(), message.body());
    }
}
