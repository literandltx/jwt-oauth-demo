package com.literandltx.jwtoauthdemo.email;

import com.literandltx.jwtoauthdemo.email.adapter.EmailSender;
import com.literandltx.jwtoauthdemo.email.strategy.EmailStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final EmailSender sender;
    private final ApplicationEventPublisher events;

    public void send(String to, EmailStrategy strategy) {
        events.publishEvent(new EmailRequest(to, strategy));
    }

    @Async
    @TransactionalEventListener(fallbackExecution = true)
    public void deliver(EmailRequest request) {
        try {
            EmailMessage emailMessage = new EmailMessage(
                    request.to(),
                    request.strategy().subject(),
                    request.strategy().body()
            );
            sender.send(emailMessage);
        } catch (RuntimeException e) {
            log.error("Email failed: type={}", request.strategy().getClass().getSimpleName(), e);
        }
    }

}
