package com.playlistApp.app;

import java.io.File;
import java.io.FileWriter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Parser {
	public static void main(String[] args) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			JsonNode root = mapper.readTree(new File(".essentials/Docs.json"));
			JsonNode items = root.path("items");
			FileWriter writer = new FileWriter(".essentials/Parsed.txt", true);

			for (JsonNode item: items) {
				JsonNode track = item.path("track");
				String name = track.path("name").asText();
				String artist = track.path("artists").get(0).path("name").asText();
				String searchQuery = name+" "+artist;

				writer.append(searchQuery + "\n");
			}
			writer.close();
		} catch (Exception e) {
			System.out.println(e);
			e.printStackTrace();
		}
	}
}
