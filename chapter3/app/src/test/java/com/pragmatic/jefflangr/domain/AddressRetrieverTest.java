package com.pragmatic.jefflangr.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pragmatic.jefflangr.util.Http;
import com.pragmatic.jefflangr.util.HttpImplementation;

class AddressRetrieverTest {
	static final double LATITUDE = 48.253832318;
	static final double LONGITUDE = 13.03499986;

	@Test
	@Tag("slow")
	void testRetrievedAddress0() {
		var retriever = new AddressRetriever(new HttpImplementation());
		var retrievedAddress = retriever.retrieve(LATITUDE, LONGITUDE);

		assertEquals("Salzburger Straße", retrievedAddress.road());
		assertEquals(null, retrievedAddress.city());
		assertEquals("Oberösterreich", retrievedAddress.state());
		assertEquals("5280", retrievedAddress.postcode());
	}

	@Test
	void testRetrievedAddress1() {
		// a stub/test double supplants real behavior with a method that returns a hardcoded value
		Http mockedUpData = url -> """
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
			receives the HTTP stub instance (mockedUpData) as its argument.
		- When executed, the retrieve method formats a URL using parameters passed to it. 
		-	Then, within retrieve(), the get method is invoked on the http field.
		- The rest of retrieve() parses the hardcoded JSON string (returned by the stub) & 
			populates an Address object accordingly.
		- The test verifies, via several assertEquals calls, elements of the returned Address object.
		- retrieve() is oblivious to whether mockedUpData references a stub or the real implementation.
		- In this example, the stub represents a “single use test case” for purposes of 1 test.		
		*/
		var retriever = new AddressRetriever(mockedUpData);
		var retrievedAddress = retriever.retrieve(LATITUDE, LONGITUDE);

		assertEquals(null, retrievedAddress.house_number());
		assertEquals("Salzburger Straße", retrievedAddress.road());
		assertEquals(null, retrievedAddress.city());
		assertEquals("Oberösterreich", retrievedAddress.state());
		assertEquals("5280", retrievedAddress.postcode());
	}

	@Test
	void testDifferentCountryCode() {
		Http mockedUpData = url -> """
			{"address": {"country_code": "us"}}
		""";

		var retriever = new AddressRetriever(mockedUpData);

		/*
		- This is another test that creates a completely different stub (also named mockedUpData).
		- This test takes advantage of the fact that the one conditional in the retrieve method checks 
			only country_code, throwing an exception when it's anything but the lowercase string "at".
		*/
		assertThrows(
			UnsupportedOperationException.class,
      () -> retriever.retrieve(LATITUDE, LONGITUDE)
		);
	}
}
