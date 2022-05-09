package com.church.attendancemanager.service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nonnull;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

import com.church.attendancemanager.model.googlesheetsummary.AbstractSummaryParser;
import com.church.attendancemanager.model.googlesheetsummary.SummaryParserFactory;
import com.church.attendancemanager.model.googlesheetsummary.SummaryType;
import com.church.attendancemanager.model.manager.entity.Grade;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.common.collect.ImmutableList;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class GoogleSheetService {

	private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/yyyy");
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
	private static Sheets service;

	static {
		ImmutableList.Builder<Grade> builder = ImmutableList.builder();
		builder.add(Grade.KID).add(Grade.TEEN).add(Grade.ADULT).add(Grade.ELDER);
		grades = builder.build();
	}

	@Nonnull
	private final SummaryParserFactory summaryParserFactory;

	@Value("${first.sunday.date}")
	private String firstSundayDateStr;

	private static void setUp() throws GeneralSecurityException, IOException {
		final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
		service = new Sheets.Builder(HTTP_TRANSPORT, JSON_FACTORY, getCredentials(HTTP_TRANSPORT))
				.setApplicationName(APPLICATION_NAME)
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
						.setApprovalPrompt("force")
						.build();
		LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
		return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
	}

	public void test() throws IOException, GeneralSecurityException {
		// Build a new authorized API client service.
		final NetHttpTransport HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
		final String spreadsheetId = "1N0-Jh8LEa1egmDnoAqkZ9DTw1SD_X5tKPw-y-lsKHws";
		final String range = "查經班!A1:K30";
		Sheets service = new Sheets.Builder(HTTP_TRANSPORT, JSON_FACTORY, getCredentials(HTTP_TRANSPORT))
				.setApplicationName(APPLICATION_NAME)
				.build();
		ValueRange response = service.spreadsheets().values().get(spreadsheetId, range).execute();
		List<List<Object>> values = response.getValues();
		if (values == null || values.isEmpty()) {
			System.out.println("No data found.");
		} else {
			System.out.println("Name, Major");
			for (List<Object> row : values) {
				// Print columns A and E, which correspond to indices 0 and 4.
				System.out.printf("%s, %s\n", row.get(0), row.get(4));
			}
		}
	}

	public Pair<String, Boolean> getWeeklySummaryMessage(final LocalDate currentDate) {
		try {
			setUp();
		} catch (GeneralSecurityException | IOException e) {
			e.printStackTrace();
			log.error("Failed to setup connection to Google Sheet, error: {}", e.getMessage());
			return Pair.of("Failed to setup connection to Google Sheet.", false);
		}
		boolean isComplete = false;
		AbstractSummaryParser mainSummaryParser = summaryParserFactory.getParser(SummaryType.MAIN, null, service,
				formatter, 0);

		Pair<String, Boolean> mainSummaryMessageIsDonePair = mainSummaryParser.getSummaryMessage(currentDate);
		String mainSummaryMsg = null;
		if (mainSummaryMessageIsDonePair != null) {
			mainSummaryMsg = mainSummaryMessageIsDonePair.getFirst();
			isComplete = mainSummaryMessageIsDonePair.getSecond();
		}

		StringBuilder message = new StringBuilder();

		int currentRowNum = getRowOffsetByCurrentDate(currentDate);

		for (Grade grade : grades) {
			AbstractSummaryParser parser = summaryParserFactory.getParser(SummaryType.GRADE, grade, service, formatter,
					currentRowNum);
			Pair<String, Boolean> summaryMessageIsDonePair = parser.getSummaryMessage(currentDate);
			String summaryMessage = null;
			if (summaryMessageIsDonePair != null) {
				summaryMessage = summaryMessageIsDonePair.getFirst();
				isComplete |= summaryMessageIsDonePair.getSecond();
			}
			if (summaryMessage != null) {
				message.append("\n");
				message.append(summaryMessage);
			}
		}

		if (mainSummaryMsg != null) {
			message.append("\n");
			message.append(mainSummaryMsg);
		}

		if (message.length() == 0) {
			message.append("No summary message can be generated.");
		}

		return Pair.of(message.toString(), isComplete);
	}

	private int getRowOffsetByCurrentDate(final LocalDate localDate) {
		LocalDate firstSunday = LocalDate.parse(firstSundayDateStr, formatter);
		var diff = firstSunday.until(localDate, ChronoUnit.DAYS);
		return (int) (diff / 7);
	}
}
