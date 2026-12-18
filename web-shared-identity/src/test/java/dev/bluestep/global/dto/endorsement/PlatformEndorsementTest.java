package dev.bluestep.global.dto.endorsement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The 6.16.0 endorsement catalog. */
@DisplayName("6.16.0 platform endorsement catalog")
class PlatformEndorsementTest {

	/**
	 * web's {@code myassn.security.Endorsement} at e8ae2d0ade (6.60.0), in its own (alphabetical) order. A web test
	 * pins the monolith's enum to this catalog; this pins the catalog to what was read there.
	 */
	static final List<String> WEB_ENUM = List.of("ADVANCED_QUERY",
			"ADVANCED_QUERY_RAW_TABLES", "AITOOLS", "AI_PRICING", "AL_TECH", "ALLOW_SCRIPT_INJECTION", "BLUESTEP_CORP",
			"CLIENT_ENDORSE", "COMMUNITYCC", "ENGINEER", "ENDPOINT", "ENDORSE", "FEEDBACK_TRIAGE", "FORMHISTORY", "GIT_FULL",
			"GIT_GENERAL", "GLOBALUSERS", "GRANT_ADVANCED_QUERY", "GRANT_ADVANCED_QUERY_RAW_TABLES", "GRANT_ENDPOINT",
			"GRANT_GIT_GENERAL",
			"GRANT_KNOWLEDGE_BASE", "KNOWLEDGE_BASE", "LOG_VIEWER", "NOTBLUESTEPEMPLOYEE", "ONE_SITE_ENGINEER",
			"ORG_LOGS", "TABLE_PARTITIONING", "TECH", "UBERTECH");

	@Test
	@DisplayName("one constant per monolith constant, in a stable catalog order grouped as the groups are ordered")
	void catalog() {
		assertEquals(WEB_ENUM.stream().sorted().toList(), PlatformEndorsement.monolithCatalog().stream()
				.map(PlatformEndorsement::id).sorted().toList());
		assertEquals(PlatformEndorsement.catalog().stream()
				.filter(endorsement -> !PlatformEndorsement.WEB_SHARED_ONLY.contains(endorsement)).toList(),
				PlatformEndorsement.monolithCatalog(), "the catalog less web-shared's own, in catalog order");
		assertFalse(PlatformEndorsement.monolithCatalog().contains(PlatformEndorsement.CONSOLE_ACCESS));
		assertTrue(PlatformEndorsement.catalog().contains(PlatformEndorsement.CONSOLE_ACCESS));
		assertEquals(List.of("ENGINEER", "UBERTECH", "TECH", "ENDORSE", "GLOBALUSERS", "CLIENT_ENDORSE",
				"CONSOLE_ACCESS", "GRANT_ENDPOINT", "GRANT_GIT_GENERAL", "GRANT_KNOWLEDGE_BASE", "GRANT_ADVANCED_QUERY",
				"GRANT_ADVANCED_QUERY_RAW_TABLES", "AITOOLS", "AI_PRICING", "ORG_LOGS", "LOG_VIEWER", "FEEDBACK_TRIAGE",
				"KNOWLEDGE_BASE", "GIT_GENERAL", "GIT_FULL", "ENDPOINT", "TABLE_PARTITIONING", "FORMHISTORY",
				"ONE_SITE_ENGINEER", "ALLOW_SCRIPT_INJECTION", "ADVANCED_QUERY", "ADVANCED_QUERY_RAW_TABLES",
				"NOTBLUESTEPEMPLOYEE", "BLUESTEP_CORP", "AL_TECH", "COMMUNITYCC"),
				PlatformEndorsement.catalog().stream().map(PlatformEndorsement::id).toList());
		List<EndorsementGroup> groups = PlatformEndorsement.catalog().stream().map(PlatformEndorsement::group).toList();
		for (int i = 1; i < groups.size(); i++) {
			assertTrue(groups.get(i - 1).compareTo(groups.get(i)) <= 0, "grouped at " + i);
		}
		assertEquals(Arrays.asList(EndorsementGroup.values()), groups.stream().distinct().toList());
	}

	/**
	 * 6.22.0: CONSOLE_ACCESS is web-shared's own, the temporary Console gate. The monolith has no constant for it, so a
	 * pin against its enum must leave it out, and it is listed nowhere in {@link #WEB_ENUM}: web keeps it as free text
	 * ({@code User.delimitedStringToSet} splits {@code attribs} with no enum parse; its edit form round-trips the
	 * textarea; sign-in captures the raw token set), and it opens no monolith gate.
	 */
	@Test
	@DisplayName("CONSOLE_ACCESS is an administration id of web-shared's own, unknown to the monolith's enum")
	void consoleAccess() {
		assertEquals(java.util.Set.of(PlatformEndorsement.CONSOLE_ACCESS), PlatformEndorsement.WEB_SHARED_ONLY);
		assertEquals(EndorsementGroup.ADMINISTRATION, PlatformEndorsement.CONSOLE_ACCESS.group());
		assertEquals("Console access", PlatformEndorsement.CONSOLE_ACCESS.label());
		assertEquals(List.of(), PlatformEndorsement.CONSOLE_ACCESS.impliedBy(), "nothing else opens it");
		assertFalse(WEB_ENUM.contains(PlatformEndorsement.CONSOLE_ACCESS.id()));
		for (PlatformEndorsement endorsement : PlatformEndorsement.values()) {
			assertFalse(endorsement.impliedBy().contains(PlatformEndorsement.CONSOLE_ACCESS));
		}
		assertTrue(PlatformEndorsement.fromId("console_access").isEmpty());
	}

	@Test
	@DisplayName("ids match exactly and case-sensitively, as the monolith matches them")
	void fromId() {
		assertEquals(Optional.of(PlatformEndorsement.ENGINEER), PlatformEndorsement.fromId("ENGINEER"));
		assertTrue(PlatformEndorsement.fromId("engineer").isEmpty());
		assertTrue(PlatformEndorsement.fromId(" ENGINEER").isEmpty());
		assertTrue(PlatformEndorsement.fromId("").isEmpty());
		for (PlatformEndorsement endorsement : PlatformEndorsement.values()) {
			assertEquals(endorsement.name(), endorsement.id());
			assertFalse(endorsement.label().isBlank());
			assertFalse(endorsement.description().isBlank());
		}
	}

	@Test
	@DisplayName("five endorsements have a grant right, and no grant right has one of its own")
	void grantRights() {
		assertEquals(Optional.of(PlatformEndorsement.GRANT_ENDPOINT), PlatformEndorsement.ENDPOINT.optGrantRight());
		assertEquals(Optional.of(PlatformEndorsement.GRANT_GIT_GENERAL),
				PlatformEndorsement.GIT_GENERAL.optGrantRight());
		assertEquals(Optional.of(PlatformEndorsement.GRANT_KNOWLEDGE_BASE),
				PlatformEndorsement.KNOWLEDGE_BASE.optGrantRight());
		assertEquals(Optional.of(PlatformEndorsement.GRANT_ADVANCED_QUERY),
				PlatformEndorsement.ADVANCED_QUERY.optGrantRight());
		assertEquals(Optional.of(PlatformEndorsement.GRANT_ADVANCED_QUERY_RAW_TABLES),
				PlatformEndorsement.ADVANCED_QUERY_RAW_TABLES.optGrantRight());
		assertEquals(
				List.of("KNOWLEDGE_BASE", "GIT_GENERAL", "ENDPOINT", "ADVANCED_QUERY", "ADVANCED_QUERY_RAW_TABLES"),
				PlatformEndorsement.catalog().stream().filter(endorsement -> endorsement.optGrantRight().isPresent())
						.map(PlatformEndorsement::id).toList());
		for (PlatformEndorsement endorsement : PlatformEndorsement.values()) {
			endorsement.optGrantRight()
					.ifPresent(right -> assertTrue(right.optGrantRight().isEmpty(), right + " has no grant right"));
		}
	}

	/**
	 * A grant right opens the gates its endorsement opens (web's {@code EndorsementGate}): its own endorsement's, and
	 * the gate of every endorsement that one implies. From 6.60.0 that is more than one gate for
	 * GRANT_ADVANCED_QUERY_RAW_TABLES, which also opens ADVANCED_QUERY's as ADVANCED_QUERY_RAW_TABLES does.
	 */
	@Test
	@DisplayName("a grant right implies the endorsement it covers and what that one implies, and nothing else, and says so")
	void grantRightImpliesItsEndorsement() {
		for (PlatformEndorsement endorsement : PlatformEndorsement.values()) {
			endorsement.optGrantRight().ifPresent(right -> {
				assertTrue(endorsement.impliedBy().contains(right), endorsement + " is implied by " + right);
				assertTrue(right.description().contains(" Also opens the " + endorsement.label() + " gate"),
						right + " says which gate it opens");
				assertTrue(right.description().endsWith(" on a super user's account."), right + " says on whose account");
			});
			for (PlatformEndorsement implier : endorsement.impliedBy()) {
				if (implier.id().startsWith("GRANT_")) {
					PlatformEndorsement granted = PlatformEndorsement.catalog().stream()
							.filter(candidate -> candidate.optGrantRight().equals(Optional.of(implier))).findFirst()
							.orElseThrow();
					assertTrue(granted == endorsement || endorsement.impliedBy().contains(granted),
							implier + " implies only what " + granted + " opens");
				}
			}
		}
	}

	/**
	 * 6.60.0: the advanced-query ladder, as web's {@code EndorsementGate} opens it ({@code CUSTOM_ADVANCED_QUERY} and
	 * {@code CUSTOM_ADVANCED_QUERY_RAW_TABLES}). Global lane only on web, so each says it is honoured on global identities
	 * only.
	 */
	@Test
	@DisplayName("6.60.0 advanced query ladder: the raw-tables rung and both grant rights open the first rung")
	void advancedQueryLadder() {
		assertEquals(List.of(PlatformEndorsement.GRANT_ADVANCED_QUERY, PlatformEndorsement.GRANT_ADVANCED_QUERY_RAW_TABLES,
				PlatformEndorsement.ADVANCED_QUERY_RAW_TABLES), PlatformEndorsement.ADVANCED_QUERY.impliedBy());
		assertEquals(List.of(PlatformEndorsement.GRANT_ADVANCED_QUERY_RAW_TABLES),
				PlatformEndorsement.ADVANCED_QUERY_RAW_TABLES.impliedBy());
		assertEquals(List.of(), PlatformEndorsement.GRANT_ADVANCED_QUERY.impliedBy());
		assertEquals(List.of(), PlatformEndorsement.GRANT_ADVANCED_QUERY_RAW_TABLES.impliedBy());
		for (PlatformEndorsement endorsement : List.of(PlatformEndorsement.ADVANCED_QUERY,
				PlatformEndorsement.ADVANCED_QUERY_RAW_TABLES, PlatformEndorsement.GRANT_ADVANCED_QUERY,
				PlatformEndorsement.GRANT_ADVANCED_QUERY_RAW_TABLES)) {
			assertTrue(endorsement.description().contains("Honoured on global identities only."), endorsement.id());
			assertTrue(PlatformEndorsement.monolithCatalog().contains(endorsement), endorsement + " is web's own");
		}
		assertEquals(EndorsementGroup.ADMINISTRATION, PlatformEndorsement.GRANT_ADVANCED_QUERY.group());
		assertEquals(EndorsementGroup.ADMINISTRATION, PlatformEndorsement.GRANT_ADVANCED_QUERY_RAW_TABLES.group());
		assertEquals(EndorsementGroup.CAPABILITIES, PlatformEndorsement.ADVANCED_QUERY.group());
		assertEquals(EndorsementGroup.CAPABILITIES, PlatformEndorsement.ADVANCED_QUERY_RAW_TABLES.group());
	}

	@Test
	@DisplayName("implications are the monolith's gates, in catalog order, and never self-referential")
	void impliedBy() {
		assertEquals(List.of(), PlatformEndorsement.ENGINEER.impliedBy());
		assertEquals(List.of(PlatformEndorsement.ENGINEER), PlatformEndorsement.UBERTECH.impliedBy());
		assertEquals(List.of(PlatformEndorsement.ENGINEER, PlatformEndorsement.UBERTECH),
				PlatformEndorsement.TECH.impliedBy());
		assertEquals(List.of(PlatformEndorsement.ENGINEER, PlatformEndorsement.GRANT_ENDPOINT),
				PlatformEndorsement.ENDPOINT.impliedBy());
		assertEquals(List.of(PlatformEndorsement.GRANT_GIT_GENERAL), PlatformEndorsement.GIT_GENERAL.impliedBy());
		assertEquals(List.of(PlatformEndorsement.GRANT_KNOWLEDGE_BASE), PlatformEndorsement.KNOWLEDGE_BASE.impliedBy());
		assertEquals(List.of(PlatformEndorsement.ENGINEER, PlatformEndorsement.UBERTECH, PlatformEndorsement.TECH,
				PlatformEndorsement.ENDORSE), PlatformEndorsement.GLOBALUSERS.impliedBy());
		for (PlatformEndorsement endorsement : PlatformEndorsement.values()) {
			assertFalse(endorsement.impliedBy().contains(endorsement));
		}
		assertEquals(List.of(), PlatformEndorsement.AI_PRICING.impliedBy(), "deliberately not carried by staff");
		assertEquals(List.of(), PlatformEndorsement.ONE_SITE_ENGINEER.impliedBy());
	}
}
