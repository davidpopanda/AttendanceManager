package com.church.attendancemanager.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableMap;
import com.twilio.Twilio;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TwilioWhatsappService {
	// Find your Account Sid and Token at twilio.com/user/account
	private static final String ACCOUNT_SID = "AC7722369fd76faaae5eb65931fbd6aeb8";
	private static final String AUTH_TOKEN = "49716c919c96ba119d0304690b16959a";
	private static final PhoneNumber SANDBOX_NUM = new PhoneNumber("whatsapp:+14155238886");

	@Value("${enable.whatsapp.message}")
	private boolean isSendWhatsappMessage;

	private static final ImmutableMap<String, PhoneNumber> namePhoneNumMap;
	static {
		ImmutableMap.Builder<String, PhoneNumber> builder = ImmutableMap.builder();
		builder.put("David", new PhoneNumber("whatsapp:+85267418606"))
				.put("Ingrid", new PhoneNumber("whatsapp:+85265424130"))
				.put("Susanna", new PhoneNumber("whatsapp:+852XXXXXXXX"));
		namePhoneNumMap = builder.build();
	}

	public void sendMessageTest() {
		Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
		for (PhoneNumber num : namePhoneNumMap.values()) {
			Message message = Message.creator(num, SANDBOX_NUM, "Message from your own shit app").create();
			System.out.println(message.getSid());
		}
	}

	public void sendMessageToAll(String body) {
		if (!isSendWhatsappMessage) {
			log.info("Sending Whatsapp Message is disabled");
			return;
		}
		log.info("Sending message to all phone num");
		log.info("Message body: " + body);
		Twilio.init(ACCOUNT_SID, AUTH_TOKEN);
		for (PhoneNumber num : namePhoneNumMap.values()) {
			try {
				Message message = Message.creator(num, SANDBOX_NUM, body).create();
				System.out.println(message.getSid());
			} catch (ApiException e) {
				log.warn("An exception occurs while sending message to PhoneNum: " + num + "with error message: "
						+ e.getMessage());
			}
		}
	}
}
