package com.pragmatic.jefflangr.domain;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pragmatic.jefflangr.util.Http;
import com.pragmatic.jefflangr.util.HttpImplementation;

public class AddressRetriever1 {
	private Http http = new HttpImplementation();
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

	public Address retrieve(double latitude, double longitude) {
		var latLonParams = "lat=%.6f&lon=%.6f".formatted(latitude, longitude);
		var reverseGeocodingUrl = "%s/reverse?%s&format=json".formatted(SEARCH_URL, latLonParams);

		var jsonResponse = this.http.get(reverseGeocodingUrl);
		var parsedJsonResponse = parseResponse(jsonResponse);

		var address = parsedJsonResponse.address();
		var countryCode = address.country_code();

		if(!countryCode.equals("at")) {
			throw new UnsupportedOperationException("intl address(es) only");
		}

		return address;
	}
}
