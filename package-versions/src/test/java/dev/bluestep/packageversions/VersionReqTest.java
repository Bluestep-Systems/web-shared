package dev.bluestep.packageversions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Semver ordering, tags and Cargo's requirement syntax, in memory.
 */
@DisplayName("Semver versions and Cargo requirements")
class VersionReqTest {

	private static SemVer v(final String text) {
		return SemVer.parse(text).orElseThrow(() -> new AssertionError(text));
	}

	private static boolean matches(final String requirement, final String version) {
		return VersionReq.parse(requirement).matches(v(version));
	}

	@Test
	@DisplayName("versions order as semver.org says, a prerelease below its release, build metadata ignored")
	void ordering() {
		final List<String> ascending = List.of("1.0.0-alpha", "1.0.0-alpha.1", "1.0.0-alpha.beta", "1.0.0-beta",
			"1.0.0-beta.2", "1.0.0-beta.11", "1.0.0-rc.1", "1.0.0", "1.0.1", "1.1.0", "2.0.0");
		for (int i = 0; i + 1 < ascending.size(); i++) {
			assertTrue(v(ascending.get(i)).compareTo(v(ascending.get(i + 1))) < 0, ascending.get(i));
		}
		assertEquals(v("1.2.3"), v("1.2.3+build.5"));
		assertEquals(Optional.of(v("1.4.0")), SemVer.ofTag("v1.4.0"));
		assertEquals("v1.4.0-rc.1", v("1.4.0-rc.1").tag());
		assertTrue(SemVer.ofTag("1.4.0").isEmpty(), "a tag is v and a version");
		assertTrue(SemVer.ofTag("v1.4").isEmpty(), "three numbers");
		assertTrue(SemVer.parse("01.2.3").isEmpty(), "no leading zero");
		assertTrue(SemVer.parse("1.2.3-01").isEmpty(), "no leading zero in a numeric identifier");
	}

	@Test
	@DisplayName("a bare version is a caret: 1.4 is at least 1.4.0 and below 2.0.0")
	void bareIsCaret() {
		assertTrue(matches("1.4", "1.4.0"));
		assertTrue(matches("1.4", "1.9.2"));
		assertFalse(matches("1.4", "1.3.9"));
		assertFalse(matches("1.4", "2.0.0"));
		assertTrue(matches("1", "1.0.0"));
		assertFalse(matches("1", "2.0.0"));
		assertTrue(matches("1.2.3", "1.2.3"));
		assertFalse(matches("1.2.3", "1.2.2"));
	}

	@Test
	@DisplayName("caret on 0.x pins the first non-zero number")
	void caretBelowOne() {
		assertTrue(matches("^0.2.3", "0.2.9"));
		assertFalse(matches("^0.2.3", "0.3.0"));
		assertFalse(matches("^0.2.3", "0.2.2"));
		assertTrue(matches("^0.2", "0.2.7"));
		assertFalse(matches("^0.2", "0.3.0"));
		assertTrue(matches("^0.0.3", "0.0.3"));
		assertFalse(matches("^0.0.3", "0.0.4"));
		assertTrue(matches("^0", "0.9.0"));
		assertFalse(matches("^0", "1.0.0"));
	}

	@Test
	@DisplayName("tilde allows patch-level changes, or minor when no minor is given")
	void tilde() {
		assertTrue(matches("~1.2.3", "1.2.9"));
		assertFalse(matches("~1.2.3", "1.3.0"));
		assertFalse(matches("~1.2.3", "1.2.2"));
		assertTrue(matches("~1.2", "1.2.0"));
		assertFalse(matches("~1.2", "1.3.0"));
		assertTrue(matches("~1", "1.9.0"));
		assertFalse(matches("~1", "2.0.0"));
	}

	@Test
	@DisplayName("= is exact, with open minor and patch for a partial version")
	void exact() {
		assertTrue(matches("=1.2.3", "1.2.3"));
		assertFalse(matches("=1.2.3", "1.2.4"));
		assertTrue(matches("=1.2", "1.2.8"));
		assertFalse(matches("=1.2", "1.3.0"));
		assertTrue(matches("=1", "1.8.8"));
	}

	@Test
	@DisplayName("wildcards leave a number open: * is any release, 1.* and 1.2.* are a major and a minor")
	void wildcards() {
		assertTrue(matches("*", "0.0.1"));
		assertTrue(matches("*", "37.1.0"));
		assertTrue(matches("1.*", "1.7.0"));
		assertFalse(matches("1.*", "2.0.0"));
		assertTrue(matches("1.2.*", "1.2.9"));
		assertFalse(matches("1.2.*", "1.3.0"));
		assertTrue(matches("1.x", "1.1.1"));
	}

	@Test
	@DisplayName("comparators combine as a list, all of which must hold")
	void comparatorLists() {
		assertTrue(matches(">=1.2, <1.5", "1.2.0"));
		assertTrue(matches(">=1.2, <1.5", "1.4.9"));
		assertFalse(matches(">=1.2, <1.5", "1.5.0"));
		assertFalse(matches(">=1.2, <1.5", "1.1.9"));
		assertTrue(matches(">1.2", "1.3.0"));
		assertFalse(matches(">1.2", "1.2.9"));
		assertTrue(matches("<=1.2", "1.2.9"));
		assertFalse(matches("<=1.2", "1.3.0"));
		assertTrue(matches(">1.2.3", "1.2.4"));
		assertFalse(matches(">1.2.3", "1.2.3"));
		assertTrue(matches("<2", "1.9.9"));
		assertFalse(matches("<2", "2.0.0"));
	}

	@Test
	@DisplayName("a prerelease matches only a range that names a prerelease of the same version")
	void prereleases() {
		assertFalse(matches("^1.2", "1.3.0-rc.1"), "a caret never selects a prerelease it does not name");
		assertFalse(matches(">=1.0.0", "2.0.0-alpha"));
		assertFalse(matches("*", "1.0.0-alpha"));
		assertTrue(matches("^1.3.0-rc.1", "1.3.0-rc.1"));
		assertTrue(matches("^1.3.0-rc.1", "1.3.0-rc.2"));
		assertTrue(matches("^1.3.0-rc.1", "1.3.0"));
		assertTrue(matches("^1.3.0-rc.1", "1.4.0"));
		assertFalse(matches("^1.3.0-rc.1", "1.3.0-beta.9"));
		assertFalse(matches("^1.3.0-rc.1", "1.4.0-rc.1"), "another version's prerelease is not named");
		assertTrue(matches("=1.0.0-beta.2", "1.0.0-beta.2"));
		assertTrue(matches(">=1.0.0-beta.2, <1.0.0", "1.0.0-beta.9"));
	}

	@Test
	@DisplayName("what is not a requirement is refused, and the text is kept as written")
	void malformed() {
		assertThrows(IllegalArgumentException.class, () -> VersionReq.parse(""));
		assertThrows(IllegalArgumentException.class, () -> VersionReq.parse(">=1.2,"));
		assertThrows(IllegalArgumentException.class, () -> VersionReq.parse("^"));
		assertThrows(IllegalArgumentException.class, () -> VersionReq.parse("1.2.3.4"));
		assertThrows(IllegalArgumentException.class, () -> VersionReq.parse("latest"));
		assertThrows(IllegalArgumentException.class, () -> VersionReq.parse("1.*.3"));
		assertEquals(">=1.2, <1.5", VersionReq.parse("  >=1.2, <1.5 ").text());
	}

	@Test
	@DisplayName("Finding 5: a wildcard keeps an explicit operator, as Cargo does; only a bare one is exact")
	void wildcardsKeepOperators() {
		assertFalse(matches("<1.2.*", "1.2.9"), "<1.2.* is <1.2");
		assertTrue(matches("<1.2.*", "1.1.9"));
		assertTrue(matches(">=1.2.*", "1.9.0"), ">=1.2.* is >=1.2");
		assertTrue(matches("^1.2.*", "1.9.0"), "^1.2.* is ^1.2");
		assertFalse(matches("^1.2.*", "2.0.0"));
		assertTrue(matches("~1.*", "1.9.0"));
		assertFalse(matches(">1.*", "1.9.0"), ">1.* is above every 1.x");
		assertTrue(matches(">1.*", "2.0.0"));
		assertTrue(matches("=1.*", "1.4.0"));
		assertTrue(matches("1.*.*", "1.4.2"));
	}

	@Test
	@DisplayName("Finding 6: a partial comparator still compares the prerelease, so it does not admit one another "
		+ "comparator names")
	void partialComparatorsComparePrerelease() {
		assertFalse(matches("=1.2, >=1.2.3-alpha", "1.2.3-beta"), "=1.2 needs an empty prerelease");
		assertFalse(matches("~1.2, >=1.2.3-alpha", "1.2.3-beta"), "~1.2 needs a prerelease at least empty");
		assertFalse(matches(">=1.2, >=1.2.3-alpha", "1.2.3-beta"));
		assertFalse(matches("<=1.2, >=1.2.3-alpha", "1.2.3-beta"));
		assertTrue(matches("^1.2, >=1.2.3-alpha", "1.2.3-beta"), "^1.2 leaves the minor open, as Cargo's caret does");
		assertTrue(matches(">=1.2.3-alpha", "1.2.3-beta"));
	}

	@Test
	@DisplayName("Finding 10: Cargo's strict reading: empty identifiers, leading zeros and leftovers are refused")
	void strictParsing() {
		for (final String malformed : List.of("=1.2.3-alpha.", "=1.2.3-alpha..1", "=1.2.3-", "01.2.3", "1.02", "1.2.03",
			"=1.2.3-01", "1.2.3+", "1.2.3+a..b", "1.2-alpha", "1.2.3 1.2.4", "*, 1.2", "^*", "1.*.3", "1.2.3,,1.2.4",
			"99999999999999999999.0.0", ">= ", "1.2.3-al_pha")) {
			assertThrows(IllegalArgumentException.class, () -> VersionReq.parse(malformed), malformed);
		}
		assertTrue(matches("=1.2.3-alpha.0", "1.2.3-alpha.0"));
		assertTrue(matches("1.2.3+build.007", "1.2.3"), "build identifiers may have leading zeros");
		assertTrue(matches(">= 1.2 , < 1.5", "1.4.0"), "spaces around operators and commas");
		assertTrue(matches("x", "4.0.0"));
	}
}
