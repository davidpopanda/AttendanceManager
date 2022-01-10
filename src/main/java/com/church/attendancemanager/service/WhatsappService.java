package com.church.attendancemanager.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.stereotype.Service;

@Service
public class WhatsappService {
    // Find your Account Sid and Token at twilio.com/user/account
    public static final String ACCOUNT_SID = "AC7722369fd76faaae5eb65931fbd6aeb8";
    public static final String AUTH_TOKEN = "49716c919c96ba119d0304690b16959a";
    public static final PhoneNumber DAVID_NUM = new PhoneNumber("whatsapp:+85267418606");
    public static final PhoneNumber INGRID_NUM = new PhoneNumber("whatsapp:+85265424130");
    public static final PhoneNumber SUSANNA_NUM = new PhoneNumber("whatsapp:+852XXXXXXXX");

    public void sendMessageTest() {
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
        Message message = Message.creator(DAVID_NUM,
                new PhoneNumber("whatsapp:+14155238886"),
                "Message from your own shit app").create();

        Message.creator(INGRID_NUM,
                new PhoneNumber("whatsapp:+14155238886"),
                "Hi From your boyfriend").create();
        System.out.println(message.getSid());
    }

    public void sendMessageToAll(String body){
        Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
        Message message = Message.creator(DAVID_NUM,
                new PhoneNumber("whatsapp:+14155238886"),
                body).create();

        Message.creator(INGRID_NUM,
                new PhoneNumber("whatsapp:+14155238886"),
                body).create();
        System.out.println(message.getSid());
    }
}
