package dev.bluestep.harness.dto.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

/**
 * The shared input rules, each against hostile inputs: what web's own rules refuse is refused here, by the predicate
 * and by the pattern a request's constraint uses (the two cannot drift: one compiles the other).
 */
class HarnessRepositoryRulesTest {

	static void accepts(Predicate<String> rule, String pattern, List<String> values) {
		for (String value : values) {
			assertThat(rule.test(value)).as("accepts %s", printable(value)).isTrue();
			assertThat(value.matches(pattern)).as("pattern accepts %s", printable(value)).isTrue();
		}
	}

	static void refuses(Predicate<String> rule, String pattern, List<String> values) {
		for (String value : values) {
			assertThat(rule.test(value)).as("refuses %s", printable(value)).isFalse();
			assertThat(value.matches(pattern)).as("pattern refuses %s", printable(value)).isFalse();
		}
		assertThat(rule.test(null)).isFalse();
	}

	static String printable(String value) {
		StringBuilder out = new StringBuilder();
		value.codePoints().forEach(c -> out.append(c < 0x20 || c >= 0x7f ? String.format("\\u%04x", c) : Character.toString(c)));
		return out.toString();
	}

	@Test
	void aShaIsFortyLowercaseHex() {
		accepts(HarnessRepositoryRules::isSha, HarnessRepositoryRules.SHA_PATTERN,
			List.of("0".repeat(40), "1f2e3d4c5b6a79881726354a5b6c7d8e9f001122"));
		refuses(HarnessRepositoryRules::isSha, HarnessRepositoryRules.SHA_PATTERN, List.of("", "0".repeat(39),
			"0".repeat(41), "1F2E3D4C5B6A79881726354A5B6C7D8E9F001122", "g".repeat(40), "1f2e3d4", "0".repeat(40) + "\n",
			" " + "0".repeat(39), "0".repeat(39) + "\u0000", "HEAD", "master", "0".repeat(64)));
	}

	@Test
	void aRefIsWebsBranchOrTagRule() {
		accepts(HarnessRepositoryRules::isRef, HarnessRepositoryRules.REF_PATTERN, List.of("master", "main",
			"release/2026.12", "v2.1", "feature_x-y", "0".repeat(40), "a", "A".repeat(200), "a.b", "a/b/c"));
		refuses(HarnessRepositoryRules::isRef, HarnessRepositoryRules.REF_PATTERN, List.of("", "-x", "--upload-pack=x",
			".hidden", "/abs", "_x", "a..b", "..", "../main", "main/..", "a b", "a\tb", "a\nb", "main\n", "a\u0000",
			"a\u007f", "a~1", "a^", "a:b", "a@{1}", "a*", "a?", "a[", "a\\b", "A".repeat(201), "refs/heads/../../x",
			"ma in", "mäin", "%2e%2e"));
	}

	@Test
	void aBranchIsWhatGitCheckRefFormatAccepts() {
		// bluestep-net's isGitRefName cases (src/lib/gitRef.test.ts), so Console and the wire hold one rule.
		accepts(HarnessRepositoryRules::isBranch, HarnessRepositoryRules.BRANCH_PATTERN, List.of("main", "master",
			"feature/x", "release-1.2", "v1.0.0", "a_b/c.d", "x.lockfile", "a".repeat(40), "a".repeat(200),
			"1f2e3d4c5b6a79881726354a5b6c7d8e9f001122", "release/2026.12", "v2.1", "a.b", "a/b/c", "x.lock.y"));
		refuses(HarnessRepositoryRules::isBranch, HarnessRepositoryRules.BRANCH_PATTERN, List.of("main/", "main.",
			"/main", ".main", "-main", "a..b", "a//b", "foo/.bar", "main.lock", "foo.lock/bar", "a@{b", "@", "a\\b",
			"a b", "a\u0007b", "a~b", "a^b", "a:b", "a?b", "a*b", "a[b", "", "a".repeat(201), "a/b.lock",
			"a/.", "a/..", "a/b/", "main\n", "a\u0000", "m\u00e4in", "fix#12"));
		accepts(HarnessRepositoryRules::isBranch, HarnessRepositoryRules.BRANCH_PATTERN, List.of("HEAD",
			"refs/heads/main", "0".repeat(40)));
		for (String ref : List.of("main", "a/b/c", "v2.1", "0".repeat(40))) {
			assertThat(HarnessRepositoryRules.isRef(ref)).as("a branch is a ref: %s", ref).isTrue();
		}
		for (String ref : List.of("main/", "main.", "a//b", "foo/.bar", "x.lock")) {
			assertThat(HarnessRepositoryRules.isRef(ref)).as("the ref rule alone takes %s", ref).isTrue();
		}
	}

	@Test
	void aNewBranchIsNeverReadAsSomethingElse() {
		accepts(HarnessRepositoryRules::isNewBranch, HarnessRepositoryRules.NEW_BRANCH_PATTERN, List.of("main",
			"master", "release/2026.12", "head", "HEADS", "my-HEAD", "refsx/a", "ref/a", "a/refs/b", "0".repeat(39),
			"0".repeat(41), "x.lockfile"));
		refuses(HarnessRepositoryRules::isNewBranch, HarnessRepositoryRules.NEW_BRANCH_PATTERN, List.of("HEAD",
			"0".repeat(40), "1f2e3d4c5b6a79881726354a5b6c7d8e9f001122", "1F2E3D4C5B6A79881726354A5B6C7D8E9F001122",
			"refs/heads/main", "refs/tags/v1", "refs/x", "main/", "a..b", "a//b", "foo/.bar", "main.lock", "-x", "@",
			"a@{1}", ""));
	}

	static final String LABEL_63 = "a".repeat(63) + ".";

	@Test
	void aNewSitesHostIsAWholePublicHostOfTwoLabelsOrMore() {
		String exactly253 = LABEL_63.repeat(3) + "a".repeat(61);
		assertThat(exactly253).hasSize(253);
		accepts(HarnessRepositoryRules::isSiteHost, HarnessRepositoryRules.SITE_HOST_PATTERN, List.of(
			"volunteers.demo.example.com", "a.bc", "x-1.example.com", "1.example.com", "a".repeat(63) + ".example.com",
			exactly253, "xn--bcher-kva.example.com", "shop.xn--p1ai", "xn--80ak6aa92e.xn--p1ai", "local.example.com",
			"svc.example.com", "a.internal.example.com", "a.cluster.local.example.com"));
		refuses(HarnessRepositoryRules::isSiteHost, HarnessRepositoryRules.SITE_HOST_PATTERN, List.of(
			"10.0.0.1", "169.254.169.254", "127.0.0.1", "0x7f.1", "a.b.c.123", "example.b6p-01", "web.b6p-01",
			"a.c0m", "a.b", "foo.local", "foo.svc.cluster.local", "a.cluster.local", "metadata.google.internal",
			"foo.internal", "web.svc", "label.local",
			exactly253 + "a", "xn--.example.com", "a-.example.com"));
	}

	@Test
	void aNewSitesHostHasTheBasicHostShape() {
		accepts(HarnessRepositoryRules::isSiteHost, HarnessRepositoryRules.SITE_HOST_PATTERN, List.of(
			"volunteers.demo.example.com"));
		refuses(HarnessRepositoryRules::isSiteHost, HarnessRepositoryRules.SITE_HOST_PATTERN, List.of("", "example",
			"example.", ".example.com", "a..b", "Volunteers.example.com", "*.example.com", "https://a.example.com",
			"a.example.com:443", "a.example.com/x", "-a.example.com", "a-.example.com", "a_b.example.com",
			"a".repeat(64) + ".example.com", "a.example.com\n", "a b.example.com", "xn--m\u00e4in.example.com",
			("a".repeat(60) + ".").repeat(5) + "com"));
	}

	@Test
	void aPathIsRelativeWithNoDotSegmentOrControlCharacter() {
		accepts(HarnessRepositoryRules::isPath, HarnessRepositoryRules.PATH_PATTERN, List.of("index.html",
			"src/app.js", ".github/workflows/ci.yml", "a..b/c", "a/..b", "a/b..", "...", "a/...", "docs/read me.md",
			"日本語/ファイル.txt", "a\\b", "x".repeat(4096), ".env"));
		refuses(HarnessRepositoryRules::isPath, HarnessRepositoryRules.PATH_PATTERN, List.of("", "/", "/etc/passwd",
			"//server/share", "..", "../x", "a/../b", "a/..", "./a", "a/./b", "a/.", ".", "a//b", "a/", "a\u0000b",
			"a\u0000", "\u0000", "a\nb", "a\rb", "a\tb", "a\u001fb", "a\u007fb", "a\u0085b", "a\u009fb", "a b",
			"a b", "a/\n../b", "x".repeat(4097), "../../U2-general/x", "assets/Icon\r"));
	}

	@Test
	void anAnswersPathOrRefIsWhatGitHolds() {
		accepts(s -> s.matches(HarnessRepositoryRules.DISPLAY_PATH_PATTERN), HarnessRepositoryRules.DISPLAY_PATH_PATTERN,
			List.of("assets/Icon\r", "a\tb", "a\nb", "a\u0085", "a\u2028", "../odd", "/odd", "x".repeat(4096)));
		refuses(s -> s != null && s.matches(HarnessRepositoryRules.DISPLAY_PATH_PATTERN),
			HarnessRepositoryRules.DISPLAY_PATH_PATTERN, List.of("", "a\u0000b", "x".repeat(4097)));
		accepts(s -> s.matches(HarnessRepositoryRules.DISPLAY_REF_PATTERN), HarnessRepositoryRules.DISPLAY_REF_PATTERN,
			List.of("fix#12", "m\u00e4in", "main", "-odd", "x".repeat(1024)));
		refuses(s -> s != null && s.matches(HarnessRepositoryRules.DISPLAY_REF_PATTERN),
			HarnessRepositoryRules.DISPLAY_REF_PATTERN, List.of("", "a\u0000", "a\tb", "a\nb", "a\rb", "a\u001f",
			"a\u007f", "x".repeat(1025)));
		refuses(HarnessRepositoryRules::isRef, HarnessRepositoryRules.REF_PATTERN, List.of("fix#12", "m\u00e4in"));
	}

	@Test
	void aGeneralNameIsWebsGeneralRule() {
		accepts(HarnessRepositoryRules::isGeneralName, HarnessRepositoryRules.GENERAL_NAME_PATTERN, List.of("portal",
			"a", "member-portal", "a.b_c-d", "a..b", "1", "a".repeat(100), "kb-handbook", "history", "x___1"));
		refuses(HarnessRepositoryRules::isGeneralName, HarnessRepositoryRules.GENERAL_NAME_PATTERN, List.of("",
			"Portal", "-portal", "portal-", ".portal", "portal.", "_a", "a_", "a b", "a/b", "../x", "..", ".",
			"portal.git", "a.git", "530021___46479", "1___1", "a".repeat(101), "a\u0000", "portal\n", "pörtal",
			"a%2fb", "a:b", "a\\b"));
	}

	@Test
	void aForgeNameIsOneSafeSegment() {
		accepts(HarnessRepositoryRules::isForgeName, HarnessRepositoryRules.FORGE_NAME_PATTERN, List.of("portal",
			"530021___46479", "kb-handbook", "history", "Portal", "_x", "...", "a".repeat(100)));
		refuses(HarnessRepositoryRules::isForgeName, HarnessRepositoryRules.FORGE_NAME_PATTERN, List.of("", ".", "..",
			"a/b", "../x", "a.git", "a b", "a%2f", "a:b", "a\u0000", "a\n", "a".repeat(101), "U1-system/x", "-x",
			"--upload-pack", "a.wiki", "a.rss", "a.atom"));
	}

	@Test
	void aSiteIdIsAKeyWithNoSchema() {
		accepts(HarnessRepositoryRules::isSiteId, HarnessRepositoryRules.SITE_ID_PATTERN, List.of("120062___3",
			"1___1", "999999999___999999999999999999"));
		refuses(HarnessRepositoryRules::isSiteId, HarnessRepositoryRules.SITE_ID_PATTERN, List.of("", "U2.120062___3",
			"120062___0", "0___1", "120062__3", "120062___3\n", "120062___-3", "120062___3 OR 1=1", "a___b",
			"99999999999___1", "9999999999___1", "1___9999999999999999999", "2147483648___1"));
	}

	@Test
	void aSiteNameIsOneTrimmedLine() {
		accepts(HarnessRepositoryRules::isSiteName, HarnessRepositoryRules.SITE_NAME_PATTERN, List.of("Member portal",
			"a", "Café", "x".repeat(100)));
		refuses(HarnessRepositoryRules::isSiteName, HarnessRepositoryRules.SITE_NAME_PATTERN, List.of("", " ", " a",
			"a ", "a\nb", "a\u0000", "a b", "x".repeat(101)));
	}
}
