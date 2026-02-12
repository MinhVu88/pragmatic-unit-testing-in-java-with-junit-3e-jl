package com.pragmatic.jefflangr.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalMatchers.and;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pragmatic.jefflangr.util.Http;

@ExtendWith(MockitoExtension.class)
public class AddressRetrieverTest1 {
	static final double LATITUDE = 48.253832318;
	static final double LONGITUDE = 13.03499986;

	// Mockito’s dependency injection creates an AddressRetriever0 instance & injects any @Mock fields into it
	@InjectMocks
	AddressRetriever0 retriever0;

	/*
	- When injecting mock objects, Mockito 1st seeks an appropriate constructor (AddressRetriever0). 
	- If it finds none (AddressRetriever1), it seeks an appropriate setter method, 
		and then finally, a field with the matching type.
	*/
	@InjectMocks
	AddressRetriever1 retriever1;

	@InjectMocks
	AddressRetriever2 retriever2;

	@Mock
	Http mockedUpData0;

	@Mock
	Auditor mockedUpData1;

	@Test
	void testRetrievedAddress5() {
		when(
			this.mockedUpData0.get(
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

		var retrievedAddress = this.retriever0.retrieve(LATITUDE, LONGITUDE);

		assertEquals(null, retrievedAddress.house_number());
		assertEquals("Salzburger Straße", retrievedAddress.road());
		assertEquals(null, retrievedAddress.city());
		assertEquals("Oberösterreich", retrievedAddress.state());
		assertEquals("5280", retrievedAddress.postcode());	
	}

	@Test
	void testRetrievedAddress6() {
		when(
			this.mockedUpData0.get(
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

		var retrievedAddress = this.retriever1.retrieve(LATITUDE, LONGITUDE);

		assertEquals(null, retrievedAddress.house_number());
		assertEquals("Salzburger Straße", retrievedAddress.road());
		assertEquals(null, retrievedAddress.city());
		assertEquals("Oberösterreich", retrievedAddress.state());
		assertEquals("5280", retrievedAddress.postcode());	
	}

	@Nested
	class AuditedCountryCode {
		@Test
		void testInvalidCountryCode() {
			when(mockedUpData0.get(anyString())).thenReturn("""
				{"address": {"country_code": "il"}}"""
			);

			assertThrows(
				UnsupportedOperationException.class, 
				() -> retriever2.retrieve(LATITUDE, LONGITUDE)
			);
 
			/*
			- Mockito’s verify method acts as an assertion & proves that audit() is called for
				an invalid country code, based on the declared coordinates.
			- If audit() is called with the same String arg (as specified in AddressRetriever2), the test passes.	
			*/
			verify(mockedUpData1).audit("il: invalid country code for the specified coordinates");
		}

		@Test
		void testValidCountryCode() {
			when(mockedUpData0.get(anyString())).thenReturn("""
				{"address": {"country_code": "at"}}"""
			);

			retriever2.retrieve(LATITUDE, LONGITUDE);

			/*
			- audit() is not called when the country code is “at”, which's valid according to the coordinates.
			- The never method is added to verify() as its 2nd arg in order to represent 
				the number of times verify() is expected to be invoked.
			- In this case, it's expected to never be called.
			- The any() matcher is passed to the audit method as an arg to indicate that 
				the method will never be called with anything.	
			*/
			verify(mockedUpData1, never()).audit(any());
		}

		@SuppressWarnings("unused")
		private void swallowExpectedException(Runnable r) {
			try {
				r.run();
			} catch(Exception expected) {}
		}
	}

	@Test
	void testNullReturnedWhenExceptionThrownByInvokingGet() {
		when(this.mockedUpData0.get(anyString())).thenThrow(RuntimeException.class);

		var retrievedAddress = this.retriever2.retrieve(LATITUDE, LONGITUDE);

		assertNull(retrievedAddress);
	}
}
