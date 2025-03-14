package com.church.attendancemanager.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {
	@GetMapping("/summary-page")
	public String customName() {
		System.out.println("Custom Name Page");
		// Return the name of the HTML file without the extension (i.e., index)
		return "index.html"; // This maps to
								// src/main/resources/static/index.html
	}
}
