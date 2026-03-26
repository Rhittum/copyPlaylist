package com.playlistApp.app;
/**
 * Sample Java code for youtube.search.list
 * See instructions for running these code samples locally:
 * https://developers.google.com/explorer-help/code-samples#java
 */

import com.playlistApp.app.Progress;

import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.FileReader;
import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;

import com.google.api.services.youtube.YouTube;
import com.google.api.services.youtube.YouTubeRequest;
import com.google.api.services.youtube.YouTube.PlaylistItems;
import com.google.api.services.youtube.YouTube.Youtube;
import com.google.api.services.youtube.model.SearchListResponse;
import com.google.api.services.youtube.model.Playlist;
import com.google.api.services.youtube.model.PlaylistSnippet;
import com.google.api.services.youtube.model.PlaylistStatus;
import com.google.api.services.youtube.model.PlaylistItem;
import com.google.api.services.youtube.model.PlaylistItemSnippet;
import com.google.api.services.youtube.model.ResourceId;
import com.google.api.services.youtube.model.SearchResult;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Collection;

public class App {
	private static final String CLIENT_SECRETS= "client_secret_559248362653-9r3epq8f7esnf0249ngcmga24afpr1uu.apps.googleusercontent.com.json";
	private static final String DEVELOPER_KEY = System.getenv("YOUTUBE_API_KEY");
	private static final Collection<String> SCOPES =
		Arrays.asList("https://www.googleapis.com/auth/youtube");

	private static final String APPLICATION_NAME = "API code samples";
	private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();

	/**
	 * Create an authorized Credential object.
	 *
	 * @return an authorized Credential object.
	 * @throws IOException
	 */
	public static Credential authorize(final NetHttpTransport httpTransport) throws IOException {
		// Load client secrets.
		InputStream in = App.class.getClassLoader().getResourceAsStream(CLIENT_SECRETS);
		if (in == null) {
			throw new RuntimeException("client_secret.json not found in classpath");
		}
		GoogleClientSecrets clientSecrets =
			GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));
		// Build flow and trigger user authorization request.
		GoogleAuthorizationCodeFlow flow =
			new GoogleAuthorizationCodeFlow.Builder(httpTransport, JSON_FACTORY, clientSecrets, SCOPES)
			.build();
		Credential credential =
			new AuthorizationCodeInstalledApp(flow, new LocalServerReceiver()).authorize("user");
		return credential;
	}

	/**
	 * Build and return an authorized API client service.
	 *
	 * @return an authorized API client service
	 * @throws GeneralSecurityException, IOException
	 */
	public static YouTube getService() throws GeneralSecurityException, IOException {
		final NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();
		Credential credential = authorize(httpTransport);
		return new YouTube.Builder(httpTransport, JSON_FACTORY, credential)
			.setApplicationName(APPLICATION_NAME)
			.build();
	}

	public static void addVideoToPlaylist(String videoId, YouTube youtubeService, String playlistId) throws IOException {
		ResourceId resourceId = new ResourceId();
		resourceId.setKind("youtube#video");
		resourceId.setVideoId(videoId);

		PlaylistItem playlistItem = new PlaylistItem();

		PlaylistItemSnippet playlistItemSnippet = new PlaylistItemSnippet();
		playlistItemSnippet.setPlaylistId(playlistId);
		playlistItemSnippet.setResourceId(resourceId);

		playlistItem.setSnippet(playlistItemSnippet);

		YouTube.PlaylistItems.Insert request =
			youtubeService.playlistItems()
			.insert(Arrays.asList("snippet"), playlistItem);
		PlaylistItem response = request.setKey(DEVELOPER_KEY).execute();
		System.out.println(response);
	}

	public static String createPlaylist(YouTube youtubeService, Progress p) throws IOException {
		PlaylistSnippet snippet = new PlaylistSnippet();
		snippet.setTitle("Spotify Import");
		snippet.setDescription("Playlist generated from Spotify songs");

		PlaylistStatus status = new PlaylistStatus();
		status.setPrivacyStatus("private");

		Playlist playlist = new Playlist();
		playlist.setSnippet(snippet);
		playlist.setStatus(status);

		YouTube.Playlists.Insert playlistRequest =
			youtubeService.playlists()
			.insert(Arrays.asList("snippet,status"), playlist);

		Playlist playlistResponse = playlistRequest.execute();

		String playlistId = playlistResponse.getId();
		p.setPlaylistId(playlistId);

		return playlistId;
	}

	/**
	 * Call function to create API service object. Define and
	 * execute API request. Print API response.
	 *
	 * @throws GeneralSecurityException, IOException, GoogleJsonResponseException
	 */
	public static void main(String[] args)
			throws GeneralSecurityException, IOException, GoogleJsonResponseException {
			Progress p = new Progress();

			YouTube youtubeService = getService();
			String playlistId;

			if (p.getPlaylistId().isEmpty()) playlistId = createPlaylist(youtubeService, p);
			else playlistId = p.getPlaylistId();

			BufferedReader reader = new BufferedReader(new FileReader(".essentials/Parsed.txt"));
			ArrayList<String> s = new ArrayList<String>(); 
			s.add("snippet");
			String line;
			String videoId = "";

			int progress = p.getSongsAdded();
			int i = 0;
			while ((line = reader.readLine()) != null) {
				try {
					if (i>=progress) {
						YouTube.Search.List request = youtubeService.search().list(s);
						request.setType(Arrays.asList("video"));
						SearchListResponse response = request.setMaxResults(1L)
							.setQ(line)
							.execute();

						for (SearchResult result : response.getItems()) {
							if (result.getId().getKind().equals("youtube#video")) {
								videoId = result.getId().getVideoId();
								break;
							}
						}

						addVideoToPlaylist(videoId, youtubeService, playlistId);
						i++;
						p.setSongsAdded(i);
						Thread.sleep(1000);
					} else i++;
				} catch (GoogleJsonResponseException e) {
					String reason = e.getDetails().getErrors().get(0).getReason();
					if (reason.equals("quotaExceeded") || reason.equals("dailyLimitExceeded") || reason.equals("userRateLimitExceeded")) {
						System.out.println("API quota exhausted.");
						p.setSongsAdded(i);
						break;
					}
				} catch (Exception e) {
					System.out.println("Something went wrong!" + e.getMessage());
					e.printStackTrace();
				}
			}
			reader.close();
	}
}
