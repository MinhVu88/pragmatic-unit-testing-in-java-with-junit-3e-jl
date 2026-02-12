package com.pragmatic.jefflangr.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.AdditionalMatchers.and;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pragmatic.jefflangr.util.Http;
import com.pragmatic.jefflangr.util.HttpImplementation;

class AddressRetrieverTest0 {
	static final double LATITUDE = 48.253832318;
	static final double LONGITUDE = 13.03499986;

	Http mockedUpData = mock(Http.class);

	@Test
	@Tag("slow")
	void testRetrievedAddress0() {
		var retriever = new AddressRetriever0(new HttpImplementation());
		var retrievedAddress = retriever.retrieve(LATITUDE, LONGITUDE);

		assertEquals("Salzburger Straße", retrievedAddress.road());
		assertEquals(null, retrievedAddress.city());
		assertEquals("Oberösterreich", retrievedAddress.state());
		assertEquals("5280", retrievedAddress.postcode());
	}

	@Test
	void testRetrievedAddress1() {
		// a stub/test double supplants real behavior with a method that returns a hardcoded value
		Http stub = url -> """
			{
				"address": {
        	"house_number": null,
          "road": "Salzburger Straße",
          "city": null,
          "state": "Oberösterreich",
          "postcode": "5280",
          "country_code": "at"
				}
			}
		""";

		/*
		- When this test runs, an AddressRetriever object is initialized & 
			receives the HTTP instance named stub as its argument.
		- When executed, the retrieve method formats a URL using parameters passed to it. 
		-	Then, within retrieve(), the get method is invoked on the http field.
		- The rest of retrieve() parses the hardcoded JSON string (returned by the stub) & 
			populates an Address object accordingly.
		- The test verifies, via several assertEquals calls, elements of the returned Address object.
		- retrieve() is oblivious to whether the HTTP instance references a stub or the real implementation.
		- In this example, stub represents a “single use test case” for purposes of 1 test.		
		*/
		var retriever = new AddressRetriever0(stub);
		var retrievedAddress = retriever.retrieve(LATITUDE, LONGITUDE);

		assertEquals(null, retrievedAddress.house_number());
		assertEquals("Salzburger Straße", retrievedAddress.road());
		assertEquals(null, retrievedAddress.city());
		assertEquals("Oberösterreich", retrievedAddress.state());
		assertEquals("5280", retrievedAddress.postcode());
	}

	@Test
	void testRetrievedAddress2() {
		Http mock = url -> {
			if(
				!url.contains("lat=%.6f".formatted(LATITUDE)) || 
				!url.contains("lon=%.6f".formatted(LONGITUDE))
			) {
				fail(url + " contains invalid latitude and/or longitude");
			}

			return """
			{
				"address": {
        	"house_number": null,
          "road": "Salzburger Straße",
          "city": null,
          "state": "Oberösterreich",
          "postcode": "5280",
          "country_code": "at"
				}
			}""";
		};

		var retriever = new AddressRetriever0(mock);
		var retrievedAddress = retriever.retrieve(LATITUDE, LONGITUDE);

		assertEquals(null, retrievedAddress.house_number());
		assertEquals("Salzburger Straße", retrievedAddress.road());
		assertEquals(null, retrievedAddress.city());
		assertEquals("Oberösterreich", retrievedAddress.state());
		assertEquals("5280", retrievedAddress.postcode());
	}

	@Test
	void testRetrievedAddress3() {
		// Arrange
		when(
			this.mockedUpData.get(
				contains("lat=%.6f&lon=%.6f".formatted(LATITUDE, LONGITUDE))
			)
		).thenReturn("""
			{
				"address": {
        	"house_number": null,
          "road": "Salzburger Straße",
          "city": null,
          "state": "Oberösterreich",
          "postcode": "5280",
          "country_code": "at"
				}
			}""");

		var retriever = new AddressRetriever0(this.mockedUpData);

		// Act
		var retrievedAddress = retriever.retrieve(LATITUDE, LONGITUDE);

		// Assert
		assertEquals(null, retrievedAddress.house_number());
		assertEquals("Salzburger Straße", retrievedAddress.road());
		assertEquals(null, retrievedAddress.city());
		assertEquals("Oberösterreich", retrievedAddress.state());
		assertEquals("5280", retrievedAddress.postcode());	
	}

	@Test
	void testRetrievedAddress4() {
		when(
			this.mockedUpData.get(
				and(
					contains("lat=%.6f".formatted(LATITUDE)),
					contains("lon=%.6f".formatted(LONGITUDE))
				)
			)
		).thenReturn("""
			{
				"address": {
        	"house_number": null,
          "road": "Salzburger Straße",
          "city": null,
          "state": "Oberösterreich",
          "postcode": "5280",
          "country_code": "at"
				}
			}""");

		var retriever = new AddressRetriever0(this.mockedUpData);
		var retrievedAddress = retriever.retrieve(LATITUDE, LONGITUDE);

		assertEquals(null, retrievedAddress.house_number());
		assertEquals("Salzburger Straße", retrievedAddress.road());
		assertEquals(null, retrievedAddress.city());
		assertEquals("Oberösterreich", retrievedAddress.state());
		assertEquals("5280", retrievedAddress.postcode());	
	}

	@Test
	void testDifferentCountryCode0() {
		Http stub = url -> """
			{"address": {"country_code": "us"}}
		""";

		var retriever = new AddressRetriever0(stub);

		/*
		- This is another test that creates a completely different stub (also named stub).
		- This test takes advantage of the fact that the one conditional in the retrieve method checks 
			only country_code, throwing an exception when it's anything but the lowercase string "at".
		*/
		assertThrows(
			UnsupportedOperationException.class,
      () -> retriever.retrieve(LATITUDE, LONGITUDE)
		);
	}

	@Test
	void testDifferentCountryCode1() {
		when(
			this.mockedUpData.get(anyString())
		).thenReturn(
			"""
				{"address": {"country_code": "ar"}}
			"""
		);

		var retriever = new AddressRetriever0(this.mockedUpData);

		assertThrows(
			UnsupportedOperationException.class,
      () -> retriever.retrieve(LATITUDE, LONGITUDE)
		);
	}
}
