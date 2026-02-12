package com.pragmatic.jefflangr.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("slow")
public class HttpImplementationTest {
	static final String GET_ECHO = "http://httpbin.org/response-headers?Content-Type=text/plain&custom=%s";

	@Test
	void testHttpGetRequest() {
		var result = new HttpImplementation().get(GET_ECHO.formatted("hello,%20Yamato!"));
		assertTrue(result.contains("hello, Yamato!"));
	}
}
