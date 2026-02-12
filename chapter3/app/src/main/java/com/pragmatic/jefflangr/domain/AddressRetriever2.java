package com.pragmatic.jefflangr.domain;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragmatic.jefflangr.util.Http;
import com.pragmatic.jefflangr.util.HttpImplementation;

public class AddressRetriever2 {
	private Http http = new HttpImplementation();
	private Auditor auditor = new AuditorImpl();
	private static final String SEARCH_URL = "https://nominatim.openstreetmap.org";

	private JsonResponse parseResponse(String jsonResponse) {
		var mapper = new ObjectMapper().configure(
			DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, 
			false
		);

		try {
			return mapper.readValue(jsonResponse, JsonResponse.class);
		} catch(JsonProcessingException e) {
			throw new RuntimeException(e);
		}
	}

	private String emulateGetThrowingExceptionWhenInvoked(String url) {
		try {
			return this.http.get(url);
		} catch(Exception e) {
			return null;
		}
	}

	public Address retrieve(double latitude, double longitude) {
		var latLonParams = "lat=%.6f&lon=%.6f".formatted(latitude, longitude);
		var reverseGeocodingUrl = "%s/reverse?%s&format=json".formatted(SEARCH_URL, latLonParams);

		// var jsonResponse = this.http.get(reverseGeocodingUrl);
		var jsonResponse = emulateGetThrowingExceptionWhenInvoked(reverseGeocodingUrl);
		if(jsonResponse == null) return null;

		var parsedJsonResponse = parseResponse(jsonResponse);

		var address = parsedJsonResponse.address();
		var countryCode = address.country_code();

		if(!countryCode.equals("at")) {
			this.auditor.audit("%s: invalid country code for the specified coordinates".formatted(countryCode));
			throw new UnsupportedOperationException("intl address(es) only");
		}

		return address;
	}
}
