package com.church.attendancemanager;

import com.church.service.GoogleSheetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;

import java.io.IOException;
import java.security.GeneralSecurityException;

public class AttendanceManager implements CommandLineRunner {
    @Autowired
    private GoogleSheetService googleSheetService;

    @Override
    public void run(String... args) throws Exception {
        main(args);
    }

    private void main(String[] args) {
        try {
            googleSheetService.test();
        } catch (IOException | GeneralSecurityException e) {
            e.printStackTrace();
        }
    }

}
