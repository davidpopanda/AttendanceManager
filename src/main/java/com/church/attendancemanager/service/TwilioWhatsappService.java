package com.church.attendancemanager.service;

import javax.annotation.Nonnull;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.church.attendancemanager.config.TwilioConfig;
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
	private static final PhoneNumber SANDBOX_NUM = new PhoneNumber("whatsapp:+14155238886");
	private static final ImmutableMap<String, PhoneNumber> namePhoneNumMap;

	@Nonnull
	final private TwilioConfig twilioConfig;

	// TODO stop pushing phone number to git
	static {
		ImmutableMap.Builder<String, PhoneNumber> builder = ImmutableMap.builder();
		builder.put("Susanna", new PhoneNumber("whatsapp:+85261021122"));
		// builder.put("David", new PhoneNumber("whatsapp:+85267418606"))
		// .put("Ingrid", new PhoneNumber("whatsapp:+85265424130"))
		// .put("Susanna", new PhoneNumber("whatsapp:+85261021122"))
		// .put("Rebekah", new PhoneNumber("whatsapp:+85298303578"));
		namePhoneNumMap = builder.build();
	}

	@Value("${enable.whatsapp.message}")
	private boolean isSendWhatsappMessage;

	public TwilioWhatsappService(@Nonnull TwilioConfig twilioConfig) {
		this.twilioConfig = twilioConfig;
	}

	public void sendMessageToAll(String body) {
		if (!isSendWhatsappMessage) {
			log.warn("Sending Whatsapp Message is disabled");
			return;
		}
		log.info("Sending message to all phone num");
		log.info("Message body: " + body);
		Twilio.init(twilioConfig.getAccountSid(), twilioConfig.getAuthToken());
		for (PhoneNumber num : namePhoneNumMap.values()) {
			try {
				Message message = Message.creator(num, SANDBOX_NUM, body).create();
				System.out.println(message.getSid());
			} catch (ApiException e) {
				log.error("An exception occurs while sending message to PhoneNum: " + num + "with error message: "
						+ e.getMessage());
			}
		}
	}
}
