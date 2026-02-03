package com.pragmatic.jefflangr.util;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;

public class HttpImplementation implements Http {
	@Override
	public String get(String url) {
		try(var httpClient = HttpClient.newHttpClient()) {
			var httpRequest = HttpRequest.newBuilder()
																	 .uri(URI.create(url))
																	 .build();

			try {
				var httpResponse = httpClient.send(httpRequest, BodyHandlers.ofString());
				return httpResponse.body();
			} catch(IOException | InterruptedException e) {
				throw new RuntimeException(e);
			}												 
		}
	}
}
