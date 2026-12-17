package dev.bluestep.global.dto.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.domain.DomainHost;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * 6.58.0: the registry's per-host access answer. Strict on unknown properties, so a derived
 * accessor ({@code knownVia}) leaking onto the wire fails the round trip.
 */
@DisplayName("6.58.0 registry host access")
class RegistryHostAccessWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	@Test
	void roundTripsWithExactlyItsThreeMembers() {
		RegistryHostAccessResponse answer = new RegistryHostAccessResponse("U137803",
				new DomainHost("gitsite.bluestep.net"), RegistryHostAccessResponse.VOUCHED);
		String wire = JSON.writeValueAsString(answer);
		JsonNode tree = JSON.readTree(wire);
		assertEquals(3, tree.size(), wire);
		assertEquals("U137803", tree.get("tenantId").asString());
		assertEquals("gitsite.bluestep.net", tree.get("host").asString());
		assertEquals("vouched", tree.get("via").asString());
		assertEquals(answer, JSON.readValue(wire, RegistryHostAccessResponse.class));
	}

	@Test
	void eachKnownWayReadsAsItselfAndAnUnknownOneBindsButIsNotKnown() {
		for (String via : new String[] { "fleet", "reseller", "vouched" }) {
			assertEquals(Optional.of(via), read(via).knownVia());
		}
		RegistryHostAccessResponse future = read("partner");
		assertEquals("partner", future.via());
		assertTrue(future.knownVia().isEmpty());
	}

	@Test
	void anOmittedWayIsNotKnown() {
		RegistryHostAccessResponse read = JSON.readValue("""
				{"tenantId":"U137803","host":"gitsite.bluestep.net"}
				""", RegistryHostAccessResponse.class);
		assertTrue(read.knownVia().isEmpty());
	}

	private static RegistryHostAccessResponse read(String via) {
		return JSON.readValue("""
				{"tenantId":"U137803","host":"gitsite.bluestep.net","via":"%s"}
				""".formatted(via), RegistryHostAccessResponse.class);
	}
}
