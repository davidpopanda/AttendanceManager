package com.church.attendancemanager.controller;

import java.time.LocalDate;

import javax.annotation.Nonnull;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.church.attendancemanager.service.AttendanceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/summary")
@RequiredArgsConstructor
public class SummaryController {
	@Nonnull
	private final AttendanceService attendanceService;

	@GetMapping("/message")
	@ResponseStatus(value = HttpStatus.OK)
	public ResponseEntity<String> getSummaryMessage(@RequestParam(value = "date",
		required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		String summary = attendanceService.getSummaryMessage(date);
		return new ResponseEntity<>(summary, HttpStatus.OK);
	}

	@PostMapping("/send")
	public ResponseEntity<String> sendSummary(
			@RequestParam(value = "isForceSend", required = false, defaultValue = "false") boolean isForceSend,
			@RequestParam(value = "date",
				required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		String summary = attendanceService.sendSummary(isForceSend, date);
		return new ResponseEntity<>(summary, HttpStatus.OK);
	}

	@PostMapping("/status/reset")
	public ResponseEntity<String> resetStatus() {
		Boolean response = attendanceService.resetIsCompletedStatus();
		return new ResponseEntity<>(response.toString(), HttpStatus.OK);
	}

	@GetMapping("/status")
	public ResponseEntity<String> getStatus() {
		Boolean response = attendanceService.getIsWeeklySummaryCompleted();
		return new ResponseEntity<>(response.toString(), HttpStatus.OK);
	}

}
