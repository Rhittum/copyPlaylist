package com.playlistApp.app;

import java.io.File;
import java.io.IOException;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@JsonAutoDetect(fieldVisibility = Visibility.ANY, getterVisibility = Visibility.NONE, setterVisibility = Visibility.NONE)
public class Progress {
	private int songsAdded;
	private String playlistId;
	private final String filePath;
	ObjectMapper mapper;

	public Progress() {
		this.songsAdded = 0;
		this.playlistId = "";
		this.filePath = ".essentials/Info.json";
		this.mapper = new ObjectMapper();
	}

	public int getSongsAdded() throws IOException, JsonMappingException, JsonProcessingException {
		JsonNode root = mapper.readTree(new File(filePath));
		this.songsAdded = root.path("songsAdded").asInt();
		return songsAdded;
	}

	public String getPlaylistId() throws IOException, JsonMappingException, JsonProcessingException {
		JsonNode root = mapper.readTree(new File(filePath));
		this.playlistId = root.path("playlistId").asText();
		return playlistId;
	}

	public void updateProgress() {
		try {
			mapper.writeValue(new File(filePath), this);
		} catch (Exception e) {
			System.out.println("Couldn't update Progress...");
			e.printStackTrace();
		}
	}

	public void setSongsAdded(int songsAdded) {
		this.songsAdded = songsAdded;
		updateProgress();
	}

	public void setPlaylistId(String id) {
		this.playlistId = id;
		updateProgress();
	}
}
