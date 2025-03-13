package com.church.attendancemanager.service;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nonnull;

import org.springframework.stereotype.Service;

import com.church.attendancemanager.helper.Utils;
import com.church.attendancemanager.model.googlesheetsummary.AbstractSummaryParser;
import com.church.attendancemanager.model.googlesheetsummary.SummaryParserFactory;
import com.church.attendancemanager.model.googlesheetsummary.SummaryType;
import com.church.attendancemanager.model.manager.Grade;
import com.church.attendancemanager.model.manager.dto.GradeSummary;
import com.church.attendancemanager.model.manager.dto.MainSummary;
import com.church.attendancemanager.model.manager.dto.WeeklySummary;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.common.collect.ImmutableList;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class GoogleSheetService {

	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final String APPLICATION_NAME = "Church Morning Class Attendance Manager";
	private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();
	private static final String TOKENS_DIRECTORY_PATH = "tokens";
	private static final ImmutableList<Grade> grades;
	/**
	 * Global instance of the scopes required by this quickstart. If modifying
	 * these scopes, delete your previously saved tokens/ folder.
	 */
	private static final List<String> SCOPES = Collections.singletonList(SheetsScopes.SPREADSHEETS_READONLY);
	private static final String CREDENTIALS_FILE_PATH = "/credentials.json";
	private static final String SERVER_CREDENTIALS_FILE_PATH = "src/main/resources/server_credentials.json";
	private static Sheets service;

	private static boolean manualAuthorization = false;

	static {
		ImmutableList.Builder<Grade> builder = ImmutableList.builder();
		builder.add(Grade.KID).add(Grade.TEEN).add(Grade.ADULT).add(Grade.ELDER);
		grades = builder.build();
	}

	@Nonnull
	private final SummaryParserFactory summaryParserFactory;

	private static void setUp() throws GeneralSecurityException, IOException {
		Credential credential;
		final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
		if (manualAuthorization) {
			credential = getCredentials(HTTP_TRANSPORT);
		} else {
			credential = getServerCredential();
		}
		service = new Sheets.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential).setApplicationName(APPLICATION_NAME)
				.build();
	}

	/**
	 * Creates an authorized Credential object.
	 *
	 * @param HTTP_TRANSPORT
	 *            The network HTTP Transport.
	 * @return An authorized Credential object.
	 * @throws IOException
	 *             If the credentials.json file cannot be found.
	 */
	private static Credential getCredentials(final NetHttpTransport HTTP_TRANSPORT) throws IOException {
		// Load client secrets.
		InputStream in = GoogleSheetService.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
		if (in == null) {
			throw new FileNotFoundException("Resource not found: " + CREDENTIALS_FILE_PATH);
		}
		GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

		// Build flow and trigger user authorization request.
		GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(HTTP_TRANSPORT, JSON_FACTORY,
				clientSecrets, SCOPES)
						.setDataStoreFactory(new FileDataStoreFactory(new java.io.File(TOKENS_DIRECTORY_PATH)))
						.setAccessType("offline")
						.build();
		LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
		return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
	}

	private static Credential getServerCredential() throws IOException {
		return GoogleCredential.fromStream(new FileInputStream(SERVER_CREDENTIALS_FILE_PATH)).createScoped(SCOPES);
	}

	public WeeklySummary getWeeklySummary(final LocalDate currentDate) {
		WeeklySummary weeklySummary = new WeeklySummary();
		try {
			setUp();
		} catch (GeneralSecurityException | IOException e) {
			log.error("Failed to setup connection to Google Sheet, error: {}", e.getMessage());
			weeklySummary.setErrorMessage("Failed to setup connection to Google Sheet.");
			weeklySummary.setIsSuccess(false);
			return weeklySummary;
		}

		AbstractSummaryParser mainSummaryParser = summaryParserFactory.getParser(SummaryType.MAIN, null, service,
				formatter);
		final MainSummary mainSummary = (MainSummary) mainSummaryParser.getSummary(currentDate);
		List<GradeSummary> gradeSummaryList = new ArrayList<>();
		boolean isError = false;
		for (Grade grade : grades) {
			AbstractSummaryParser parser = summaryParserFactory.getParser(SummaryType.GRADE, grade, service, formatter);
			GradeSummary gradeSummary = (GradeSummary) parser.getSummary(currentDate);
			gradeSummaryList.add(gradeSummary);
			isError |= gradeSummary.isError();
		}

		int totalStudents = 0;
		int totalTeachers = 0;
		for (GradeSummary gradeSummary : gradeSummaryList) {
			totalStudents += gradeSummary.getStudentCount();
			totalTeachers += gradeSummary.getTeacherCount();
		}
		int total = totalStudents + totalTeachers;
		mainSummary.setTotalStudentCount(totalStudents);
		mainSummary.setTotalTeacherCount(totalTeachers);
		mainSummary.setTotal(total);

		weeklySummary.setMainSummary(mainSummary);
		weeklySummary.setDate(Utils.findClosestPastSunday(currentDate));
		weeklySummary.setGradeSummaryList(gradeSummaryList);
		weeklySummary.setIsSuccess(!mainSummary.isError() && !isError);

		return weeklySummary;
	}

}
