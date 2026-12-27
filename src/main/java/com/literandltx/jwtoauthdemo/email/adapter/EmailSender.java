package com.literandltx.jwtoauthdemo.email.adapter;

import com.literandltx.jwtoauthdemo.email.EmailMessage;

public interface EmailSender {

    void send(EmailMessage message);
}
