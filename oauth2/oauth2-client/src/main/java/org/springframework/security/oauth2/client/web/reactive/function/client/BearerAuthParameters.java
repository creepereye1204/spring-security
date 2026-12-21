/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.security.oauth2.client.web.reactive.function.client;

import java.util.HashMap;
import java.util.Map;

final class BearerAuthParameters {

	private static final String BEARER = "Bearer";

	private BearerAuthParameters() {
	}

	static Map<String, String> parse(String header) {
		String challenge = header.strip();
		int start = BEARER.length();
		if (!challenge.regionMatches(true, 0, BEARER, 0, start) || challenge.length() <= start
				|| !Character.isWhitespace(challenge.charAt(start))) {
			return Map.of();
		}
		Map<String, String> parameters = new HashMap<>();
		boolean quoted = false;
		for (int i = start; i < challenge.length(); i++) {
			char ch = challenge.charAt(i);
			if (quoted && ch == '\\') {
				i++;
			}
			else if (ch == '"') {
				quoted = !quoted;
			}
			else if (!quoted && ch == ',') {
				addParameter(parameters, challenge.substring(start, i));
				start = i + 1;
			}
		}
		if (!quoted) {
			addParameter(parameters, challenge.substring(start));
		}
		return parameters;
	}

	private static void addParameter(Map<String, String> parameters, String parameter) {
		int separator = parameter.indexOf('=');
		if (separator < 1) {
			return;
		}
		String name = parameter.substring(0, separator).trim();
		String value = parameter.substring(separator + 1).trim();
		if (name.isEmpty() || value.isEmpty()) {
			return;
		}
		if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
			value = value.substring(1, value.length() - 1).replaceAll("\\\\(.)", "$1");
		}
		parameters.putIfAbsent(name, value);
	}

}
