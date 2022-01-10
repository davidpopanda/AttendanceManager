package com.church.attendancemanager.service;

import java.io.IOException;
import java.security.GeneralSecurityException;

import javax.annotation.Nonnull;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceService {
	@Nonnull
	final private GoogleSheetService googleSheetService;

	@Nonnull
	final private WhatsappService whatsappService;

	public void sendSummary() {
		log.info("Sending Summary");
		try {
			String message = googleSheetService.getSummary();
			whatsappService.sendMessageToAll(message);
		} catch (IOException | GeneralSecurityException e) {
			e.printStackTrace();
			log.error("Error occurred, message: " + e.getMessage());
			return;
		}
		log.info("Finished Sending Summary");
	}

}
