package com.church.attendancemanager.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.security.GeneralSecurityException;

@Service
@RequiredArgsConstructor
public class SchedulerService {
    @Nonnull
    final private GoogleSheetService googleSheetService;

    @Nonnull
    final private WhatsappService whatsappService;

    @Scheduled(cron = "* 1 * * * *")
    public void scheduleGetSummary(){
        try {
            String message = googleSheetService.getSummary();
            whatsappService.sendMessageToAll(message);
        } catch (IOException | GeneralSecurityException e) {
            e.printStackTrace();
        }
    }

}
