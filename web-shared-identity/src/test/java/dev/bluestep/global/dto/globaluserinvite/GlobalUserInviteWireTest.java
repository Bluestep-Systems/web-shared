package dev.bluestep.global.dto.globaluserinvite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.ToStringRedaction;
import dev.bluestep.global.dto.consoleglobaluser.ConsoleActor;
import dev.bluestep.global.dto.consoleglobaluser.ConsoleReseller;
import dev.bluestep.global.dto.consoleglobaluser.GlobalUserKind;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantaccess.ResellerKey;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.23.0 invitation shapes, and 6.30.0's bound invitations. Every fixture is fictional. */
@DisplayName("6.23.0 and 6.30.0 global-user invitation shapes")
class GlobalUserInviteWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
			.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	private static final String SECRET = "Q3VyaW91c2x5LXRoaXMtaXMtbm90LWEtcmVhbC1zZWM";

	private static final OffsetDateTime AT = OffsetDateTime.of(2026, 12, 4, 16, 0, 0, 0, ZoneOffset.UTC);

	static GlobalUserInvite invite() {
		return new GlobalUserInvite("4f6b0a52-8e1d-4c3b-9a57-2b8f4e9d1c07", GlobalUserKind.USER, null,
				List.of("U9000000000001", "U9000000000002"), List.of("U9000000000002"), List.of("TECH"),
				"Contract trainer", GlobalUserInviteStatus.PENDING, AT,
				new ConsoleActor(new GlobalUserKey(222_222L, 7L), "Sam Rivera"), null, null, null, null, null);
	}

	@Test
	@DisplayName("an invitation round-trips, with exactly its members")
	void inviteRoundTrips() {
		GlobalUserInvite invite = invite();
		String written = JSON.writeValueAsString(invite);
		assertEquals(invite, JSON.readValue(written, GlobalUserInvite.class));
		JsonNode tree = JSON.readTree(written);
		assertEquals(Set.of("id", "kind", "reseller", "organizationIds", "administratorOrganizationIds", "endorsements",
				"label", "status", "createdAt", "createdBy", "expiresAt", "acceptedAt", "acceptedUser", "revokedAt",
				"revokedBy"), Set.copyOf(tree.propertyNames()));
	}

	@Test
	@DisplayName("the created answer carries the secret on the wire and never in toString")
	void createdRedactsTheSecret() {
		GlobalUserInviteCreated created = new GlobalUserInviteCreated(invite(), SECRET);
		assertEquals(created, JSON.readValue(JSON.writeValueAsString(created), GlobalUserInviteCreated.class));
		ToStringRedaction.assertRedacts(created, "secret", SECRET);
		ToStringRedaction.assertRedacts(new GlobalUserInvitationRequest(SECRET), "secret", SECRET);
		ToStringRedaction.assertRedacts(new GlobalUserInvitationSsoTicket(SECRET, "microsoft", AT), "ticket", SECRET);
		ToStringRedaction.assertRedacts(new GlobalUserInvitationSsoTicketRequest(SECRET, "microsoft", "ntrainer", "Noor",
				"Trainer"), "secret", SECRET);
		GlobalUserInvitationSsoAcceptRequest accept = new GlobalUserInvitationSsoAcceptRequest(SECRET, "microsoft",
				"https://login.microsoftonline.com/t/v2.0", "subject-AAAAZZZZ", "noor@example.net");
		ToStringRedaction.assertRedacts(accept, "ticket", SECRET);
		assertFalse(accept.toString().contains("subject-AAAAZZZZ"));
	}

	@Test
	@DisplayName("the invitee's view has no endorsements, label, id or key")
	void invitationShowsOnlyWhatTheInviteeNeeds() {
		GlobalUserInvitation view = new GlobalUserInvitation(GlobalUserKind.USER, null,
				List.of("Harbor View", "Cedar Ridge"), List.of("Cedar Ridge"), "Sam Rivera", null);
		JsonNode tree = JSON.readTree(JSON.writeValueAsString(view));
		assertEquals(Set.of("kind", "resellerName", "organizationNames", "administratorOrganizationNames", "invitedBy",
				"expiresAt"), Set.copyOf(tree.propertyNames()));
		assertEquals(view, JSON.readValue(JSON.writeValueAsString(view), GlobalUserInvitation.class));
	}

	@Test
	@DisplayName("a create request reads omitted lists as empty and binds a reseller")
	void createRequestDefaults() {
		GlobalUserInviteCreateRequest bare = JSON.readValue("{\"kind\":\"FLEET_SUPER\",\"expiresInSeconds\":3600}",
				GlobalUserInviteCreateRequest.class);
		assertEquals(List.of(), bare.organizationIds());
		assertEquals(List.of(), bare.administratorOrganizationIds());
		assertEquals(List.of(), bare.endorsements());
		assertFalse(bare.optReseller().isPresent());
		assertTrue(VALIDATOR.validate(bare).isEmpty());
		GlobalUserInviteCreateRequest reseller = new GlobalUserInviteCreateRequest(GlobalUserKind.RESELLER_SUPER,
				new ResellerKey(1L, 2L), List.of(), List.of(), List.of(), 600L, "x");
		assertEquals(reseller, JSON.readValue(JSON.writeValueAsString(reseller), GlobalUserInviteCreateRequest.class));
	}

	@Test
	@DisplayName("a refusal binds an unknown reason as UNKNOWN, by exact name only, and carries its details")
	void refusalBinding() {
		GlobalUserInviteRefusal refusal = new GlobalUserInviteRefusal(
				GlobalUserInviteRefusal.Reason.ADMINISTRATOR_GRANT_UNAVAILABLE, "no", "U9000000000002", null, null);
		assertEquals(refusal, JSON.readValue(JSON.writeValueAsString(refusal), GlobalUserInviteRefusal.class));
		for (String name : List.of("SOMETHING_NEW", "invite_used", " INVITE_USED", "1")) {
			assertEquals(GlobalUserInviteRefusal.Reason.UNKNOWN, GlobalUserInviteRefusal.Reason.fromWire(name), name);
		}
		assertEquals(GlobalUserInviteRefusal.Reason.UNKNOWN,
				JSON.readValue("{\"message\":\"x\"}", GlobalUserInviteRefusal.class).reason());
		assertEquals(409, GlobalUserInviteRefusal.Reason.INVITE_USED.status());
		assertEquals(503, GlobalUserInviteRefusal.Reason.TENANT_UNAVAILABLE.status());
		assertEquals(422, GlobalUserInviteRefusal.Reason.INVALID_REQUEST.status());
		assertEquals(403, GlobalUserInviteRefusal.Reason.STEP_UP_REQUIRED.status());
		assertEquals(409, GlobalUserInviteRefusal.Reason.EMAIL_UNVERIFIED.status());
		assertEquals(GlobalUserInviteRefusal.Reason.EMAIL_UNVERIFIED,
				GlobalUserInviteRefusal.Reason.fromWire("EMAIL_UNVERIFIED"));
		assertEquals(25, GlobalUserInviteCreateRequest.MAX_ADMINISTRATOR_ORGANIZATIONS);
	}

	@Test
	@DisplayName("the ticket is spent on the refusals a retry cannot change, and kept on every other")
	void ticketSpending() {
		Set<GlobalUserInviteRefusal.Reason> spending = java.util.EnumSet.of(GlobalUserInviteRefusal.Reason.EMAIL_UNVERIFIED,
			GlobalUserInviteRefusal.Reason.EMAIL_TAKEN, GlobalUserInviteRefusal.Reason.IDENTITY_LINKED,
			GlobalUserInviteRefusal.Reason.USERNAME_TAKEN, GlobalUserInviteRefusal.Reason.INVITE_INVALID,
			GlobalUserInviteRefusal.Reason.INVITE_USED, GlobalUserInviteRefusal.Reason.INVITE_REVOKED,
			GlobalUserInviteRefusal.Reason.INVITE_EXPIRED, GlobalUserInviteRefusal.Reason.INVITE_LOCKED,
			GlobalUserInviteRefusal.Reason.EMAIL_MISMATCH, GlobalUserInviteRefusal.Reason.WRONG_TENANT,
			GlobalUserInviteRefusal.Reason.EMAIL_PROVEN);
		for (GlobalUserInviteRefusal.Reason reason : GlobalUserInviteRefusal.Reason.values()) {
			assertEquals(spending.contains(reason), reason.spendsTicket(), reason.name());
		}
	}

	@Test
	@DisplayName("a status binds by exact name only")
	void statusBinding() {
		assertEquals(GlobalUserInviteStatus.LOCKED, GlobalUserInviteStatus.fromWire("LOCKED"));
		assertEquals(GlobalUserInviteStatus.UNKNOWN, GlobalUserInviteStatus.fromWire("locked"));
	}

	@Test
	@DisplayName("the accepted answer, the availability shapes and a reseller invitation round-trip")
	void otherShapesRoundTrip() {
		GlobalUserInvitationAccepted accepted = new GlobalUserInvitationAccepted(new GlobalUserKey(222_222L, 9L), "n");
		assertEquals(accepted, JSON.readValue(JSON.writeValueAsString(accepted), GlobalUserInvitationAccepted.class));
		AdministratorGrantAvailability available = new AdministratorGrantAvailability(List.of("U1"));
		assertEquals(available, JSON.readValue(JSON.writeValueAsString(available), AdministratorGrantAvailability.class));
		AdministratorGrantAvailabilityRequest asked = new AdministratorGrantAvailabilityRequest(List.of("U1", "U2"));
		assertEquals(asked, JSON.readValue(JSON.writeValueAsString(asked), AdministratorGrantAvailabilityRequest.class));
		GlobalUserInvite reseller = new GlobalUserInvite("i", GlobalUserKind.RESELLER_SUPER,
				new ConsoleReseller(new ResellerKey(1L, 2L), null), List.of(), List.of(), List.of(), "",
				GlobalUserInviteStatus.REVOKED, AT, new ConsoleActor(new GlobalUserKey(222_222L, 7L), null), AT, null,
				null, AT, new ConsoleActor(new GlobalUserKey(222_222L, 8L), "Morgan"));
		assertEquals(reseller, JSON.readValue(JSON.writeValueAsString(reseller), GlobalUserInvite.class));
	}

	private static final String PHONE = "+16025550147";

	private static final String EMAIL = "noor.trainer@example.net";

	static GlobalUserInvite boundInvite() {
		return new GlobalUserInvite("4f6b0a52-8e1d-4c3b-9a57-2b8f4e9d1c07", GlobalUserKind.USER, null,
				List.of("U9000000000001"), List.of(), List.of(), "Contract trainer",
				GlobalUserInviteStatus.AWAITING_CONFIRMATION, AT,
				new ConsoleActor(new GlobalUserKey(222_222L, 7L), "Sam Rivera"), AT.plusDays(3), AT.plusHours(1),
				new GlobalUserKey(222_222L, 12L), null, null, EMAIL, PHONE, AT.plusMinutes(30),
				InvitationEmailProof.SINGLE_SIGN_ON, AT.plusMinutes(20), null, null,
				new GlobalUserInviteActions(true, false, true), null);
	}

	@Test
	@DisplayName("6.30.0: a bound invitation round-trips with its new members; a 6.23.0 one writes none of them")
	void boundInviteRoundTrips() {
		GlobalUserInvite bound = boundInvite();
		String written = JSON.writeValueAsString(bound);
		assertEquals(bound, JSON.readValue(written, GlobalUserInvite.class));
		JsonNode tree = JSON.readTree(written);
		assertTrue(tree.has("email") && tree.has("phone") && tree.has("allowedActions") && tree.has("emailProvenVia"));
		assertFalse(tree.has("confirmedAt"), "an absent 6.30.0 member stays off the wire");
		assertEquals("SINGLE_SIGN_ON", tree.get("emailProvenVia").asString());
		assertFalse(JSON.readTree(JSON.writeValueAsString(invite())).has("email"));
		assertFalse(bound.toString().contains(EMAIL), bound.toString());
		assertFalse(bound.toString().contains(PHONE), bound.toString());
		for (java.lang.reflect.RecordComponent each : GlobalUserInvite.class.getRecordComponents()) {
			assertTrue(bound.toString().contains(each.getName() + "="), each.getName());
		}
	}

	@Test
	@DisplayName("6.30.0: the invitee's view carries hints and proofs, never the full address or number")
	void boundInvitationView() {
		GlobalUserInvitation view = new GlobalUserInvitation(GlobalUserKind.FLEET_SUPER, null, List.of(), List.of(),
				"Sam Rivera", AT, "n***@bluestep.net", null, false, new InvitationRequiredSignIn("microsoft", "BlueStep"),
				false, false, false, GlobalUserInviteStatus.PENDING);
		String written = JSON.writeValueAsString(view);
		assertEquals(view, JSON.readValue(written, GlobalUserInvitation.class));
		JsonNode tree = JSON.readTree(written);
		assertFalse(tree.has("phoneHint"));
		assertEquals("microsoft", tree.get("requiredSignIn").get("provider").asString());
		GlobalUserInvitation old = new GlobalUserInvitation(GlobalUserKind.USER, null, List.of(), List.of(), "Sam", null);
		assertEquals(Set.of("kind", "resellerName", "organizationNames", "administratorOrganizationNames", "invitedBy",
				"expiresAt"), Set.copyOf(JSON.readTree(JSON.writeValueAsString(old)).propertyNames()));
	}

	@Test
	@DisplayName("6.37.0: a held sign-in is named by its provider, and left off the wire when none is held")
	void signedInWith() {
		GlobalUserInvitation held = new GlobalUserInvitation(GlobalUserKind.USER, null, List.of("Acme"), List.of(),
				"Sam Rivera", AT, "n***@example.com", "(\u2022\u2022\u2022) \u2022\u2022\u2022-0147", true, null,
				true, false, true, GlobalUserInviteStatus.PHONE_PROVEN, "google");
		String written = JSON.writeValueAsString(held);
		assertEquals(held, JSON.readValue(written, GlobalUserInvitation.class));
		assertEquals("google", JSON.readTree(written).get("signedInWith").asString());
		GlobalUserInvitation none = new GlobalUserInvitation(GlobalUserKind.USER, null, List.of(), List.of(), "Sam",
				AT, "n***@example.com", null, false, null, true, false, false, GlobalUserInviteStatus.PENDING);
		assertFalse(JSON.readTree(JSON.writeValueAsString(none)).has("signedInWith"));
		assertFalse(none.optSignedInWith().isPresent());
	}

	@Test
	@DisplayName("6.30.0: a create request binds email and phone, a 6.23.0 one has neither, and toString hides both")
	void createRequestBindsAddressAndPhone() {
		GlobalUserInviteCreateRequest bound = JSON.readValue("{\"kind\":\"USER\",\"expiresInSeconds\":3600,"
				+ "\"organizationIds\":[\"U1\"],\"email\":\"" + EMAIL + "\",\"phone\":\"(602) 555-0147\"}",
				GlobalUserInviteCreateRequest.class);
		assertEquals(EMAIL, bound.optEmail().orElseThrow());
		assertEquals("(602) 555-0147", bound.optPhone().orElseThrow());
		assertTrue(VALIDATOR.validate(bound).isEmpty());
		assertFalse(bound.toString().contains(EMAIL), bound.toString());
		assertFalse(bound.toString().contains("555-0147"), bound.toString());
		GlobalUserInviteCreateRequest old = new GlobalUserInviteCreateRequest(GlobalUserKind.FLEET_SUPER, null, List.of(),
				List.of(), List.of(), 600L, null);
		assertFalse(old.optEmail().isPresent());
		JsonNode tree = JSON.readTree(JSON.writeValueAsString(old));
		assertFalse(tree.has("email") || tree.has("phone"));
		GlobalUserInviteCreateRequest tooLong = new GlobalUserInviteCreateRequest(GlobalUserKind.USER, null, List.of(),
				List.of(), List.of(), 600L, null, "a".repeat(255), null);
		assertFalse(VALIDATOR.validate(tooLong).isEmpty());
		assertEquals(30L * 24 * 60 * 60, GlobalUserInviteCreateRequest.MAX_USER_EXPIRY_SECONDS);
	}

	@Test
	@DisplayName("6.30.0: the new statuses, reasons and proofs bind by exact name; unknown ones bind UNKNOWN")
	void newValuesBind() {
		for (GlobalUserInviteStatus status : List.of(GlobalUserInviteStatus.EMAIL_PROVEN,
				GlobalUserInviteStatus.PHONE_PROVEN, GlobalUserInviteStatus.AWAITING_CONFIRMATION,
				GlobalUserInviteStatus.CONFIRMED)) {
			assertEquals(status, JSON.readValue("\"" + status.name() + "\"", GlobalUserInviteStatus.class));
		}
		assertEquals(GlobalUserInviteStatus.UNKNOWN, GlobalUserInviteStatus.fromWire("confirmed"));
		assertEquals(InvitationEmailProof.MAILED_CODE, InvitationEmailProof.fromWire("MAILED_CODE"));
		assertEquals(InvitationEmailProof.UNKNOWN, InvitationEmailProof.fromWire("PIGEON"));
		assertEquals(429, GlobalUserInviteRefusal.Reason.RESEND_TOO_SOON.status());
		assertEquals(429, GlobalUserInviteRefusal.Reason.TEXT_LIMIT.status());
		assertEquals(503, GlobalUserInviteRefusal.Reason.TEXTS_UNAVAILABLE.status());
		assertEquals(503, GlobalUserInviteRefusal.Reason.FLEET_SUPER_SSO_UNCONFIGURED.status());
		assertEquals(422, GlobalUserInviteRefusal.Reason.CODE_INVALID.status());
		assertEquals(409, GlobalUserInviteRefusal.Reason.WRONG_TENANT.status());
		assertEquals(409, GlobalUserInviteRefusal.Reason.NOT_AWAITING_CONFIRMATION.status());
		assertEquals(409, GlobalUserInviteRefusal.Reason.SIGN_IN_REQUIRED.status());
		assertFalse(GlobalUserInviteRefusal.Reason.SIGN_IN_REQUIRED.spendsTicket());
		GlobalUserInviteRefusal limited = GlobalUserInviteRefusal.retryAfter(GlobalUserInviteRefusal.Reason.CODE_LIMIT,
				"Wait.", 1800L);
		String written = JSON.writeValueAsString(limited);
		assertEquals(limited, JSON.readValue(written, GlobalUserInviteRefusal.class));
		JsonNode tree = JSON.readTree(written);
		assertEquals(1800L, tree.get("retryAfterSeconds").asLong());
		assertFalse(tree.has("attemptsLeft"));
		assertFalse(JSON.readTree(JSON.writeValueAsString(new GlobalUserInviteRefusal(
				GlobalUserInviteRefusal.Reason.INVITE_USED, "x"))).has("retryAfterSeconds"));
		GlobalUserInviteRefusal wrong = new GlobalUserInviteRefusal(GlobalUserInviteRefusal.Reason.CODE_INVALID, "No.",
				null, null, null, null, 7, null);
		assertEquals(7, JSON.readValue(JSON.writeValueAsString(wrong), GlobalUserInviteRefusal.class)
				.optAttemptsLeft().orElseThrow());
	}

	@Test
	@DisplayName("6.30.0: every record carrying a secret, code, password, address or number prints it redacted")
	void newShapesRedact() {
		ToStringRedaction.assertRedacts(new GlobalUserInvitationCodeRequest(SECRET, "482913"), "secret", SECRET);
		assertFalse(new GlobalUserInvitationCodeRequest(SECRET, "482913").toString().contains("482913"));
		GlobalUserInvitationCodeAcceptRequest accept = new GlobalUserInvitationCodeAcceptRequest(SECRET, "ntrainer",
				"Noor", "Trainer", "482913", "correct horse battery");
		ToStringRedaction.assertRedacts(accept, "password", "correct horse battery");
		assertFalse(accept.toString().contains("482913") || accept.toString().contains(SECRET));
		ToStringRedaction.assertRedacts(new GlobalUserInviteEmailCorrection(EMAIL), "email", EMAIL);
		ToStringRedaction.assertRedacts(new GlobalUserInvitePhoneCorrection(PHONE), "phone", PHONE);
		GlobalUserInvitationSsoAcceptRequest sso = new GlobalUserInvitationSsoAcceptRequest(SECRET, "microsoft",
				"https://login.microsoftonline.com/t/v2.0", "subject-AAAAZZZZ", EMAIL, "tenant-guid");
		ToStringRedaction.assertRedacts(sso, "email", EMAIL);
		assertEquals(sso, JSON.readValue(JSON.writeValueAsString(sso), GlobalUserInvitationSsoAcceptRequest.class));
		assertFalse(JSON.readTree(JSON.writeValueAsString(new GlobalUserInvitationSsoAcceptRequest(SECRET, "microsoft",
				"i", "s", EMAIL))).has("tenantId"));
	}

	@Test
	@DisplayName("6.32.0: the options say per kind whether a phone is collected; an unknown requirement binds UNKNOWN")
	void phoneKindsRoundTrip() {
		GlobalUserInviteOptions options = new GlobalUserInviteOptions(List.of(GlobalUserKind.values()),
				List.of(new InviteKindEmailDomain(GlobalUserKind.FLEET_SUPER, "bluestep.net")), List.of(),
				List.of(new InviteKindPhone(GlobalUserKind.FLEET_SUPER, InvitePhoneRequirement.REFUSED),
						new InviteKindPhone(GlobalUserKind.RESELLER_SUPER, InvitePhoneRequirement.NOT_COLLECTED),
						new InviteKindPhone(GlobalUserKind.USER, InvitePhoneRequirement.NOT_COLLECTED)));
		String written = JSON.writeValueAsString(options);
		assertEquals(options, JSON.readValue(written, GlobalUserInviteOptions.class));
		assertEquals("NOT_COLLECTED", JSON.readTree(written).get("phoneKinds").get(2).get("requirement").asString());
		assertEquals(InvitePhoneRequirement.NOT_COLLECTED, options.phoneFor(GlobalUserKind.USER));
		assertEquals(InvitePhoneRequirement.REFUSED, options.phoneFor(GlobalUserKind.FLEET_SUPER));
		assertFalse(InvitePhoneRequirement.NOT_COLLECTED.collected());
		assertTrue(InvitePhoneRequirement.REQUIRED.collected());
		assertEquals(InvitePhoneRequirement.UNKNOWN, JSON.readValue("{\"kind\":\"USER\",\"requirement\":\"LATER\"}",
				InviteKindPhone.class).requirement());
		GlobalUserInviteOptions partial = new GlobalUserInviteOptions(List.of(GlobalUserKind.USER), List.of(), List.of(),
				List.of(new InviteKindPhone(GlobalUserKind.USER, InvitePhoneRequirement.REQUIRED)));
		assertEquals(InvitePhoneRequirement.UNKNOWN, partial.phoneFor(GlobalUserKind.RESELLER_SUPER));
	}

	@Test
	@DisplayName("6.30.0: the Console's summary, options, awaiting answer and code-sent round-trip")
	void consoleShapesRoundTrip() {
		GlobalUserInviteSummary summary = new GlobalUserInviteSummary(3, 1);
		assertEquals(summary, JSON.readValue(JSON.writeValueAsString(summary), GlobalUserInviteSummary.class));
		GlobalUserInviteOptions options = new GlobalUserInviteOptions(List.of(GlobalUserKind.values()),
				List.of(new InviteKindEmailDomain(GlobalUserKind.FLEET_SUPER, "bluestep.net")),
				List.of(new ResellerKey(1L, 2L)));
		assertEquals(options, JSON.readValue(JSON.writeValueAsString(options), GlobalUserInviteOptions.class));
		assertFalse(JSON.readTree(JSON.writeValueAsString(options)).has("phoneKinds"));
		assertEquals(InvitePhoneRequirement.REFUSED, options.phoneFor(GlobalUserKind.FLEET_SUPER));
		assertEquals(InvitePhoneRequirement.REQUIRED, options.phoneFor(GlobalUserKind.USER));
		GlobalUserInviteAwaiting awaiting = new GlobalUserInviteAwaiting(true, "Sam Rivera");
		assertEquals(awaiting, JSON.readValue(JSON.writeValueAsString(awaiting), GlobalUserInviteAwaiting.class));
		GlobalUserInviteAwaitingRequest asked = new GlobalUserInviteAwaitingRequest(new GlobalUserKey(222_222L, 12L));
		assertEquals(asked, JSON.readValue(JSON.writeValueAsString(asked), GlobalUserInviteAwaitingRequest.class));
		GlobalUserInvitationCodeSent sent = new GlobalUserInvitationCodeSent("(\u2022\u2022\u2022) \u2022\u2022\u2022-0147",
				AT.plusMinutes(10));
		assertEquals(sent, JSON.readValue(JSON.writeValueAsString(sent), GlobalUserInvitationCodeSent.class));
	}

	@Test
	@DisplayName("6.35.0: the link mail's request and answer round-trip, redact, and LINK_MAIL_LIMIT binds")
	void linkMailShapes() {
		GlobalUserInviteLinkMailRequest asked = new GlobalUserInviteLinkMailRequest(SECRET, EMAIL);
		String written = JSON.writeValueAsString(asked);
		assertEquals(asked, JSON.readValue(written, GlobalUserInviteLinkMailRequest.class));
		assertEquals(Set.of("secret", "email"), Set.copyOf(JSON.readTree(written).propertyNames()));
		ToStringRedaction.assertRedacts(asked, "secret", SECRET);
		assertFalse(asked.toString().contains(EMAIL));
		assertTrue(VALIDATOR.validate(asked).isEmpty());
		assertFalse(VALIDATOR.validate(new GlobalUserInviteLinkMailRequest(SECRET,
				"a".repeat(GlobalUserInviteCreateRequest.MAX_EMAIL + 1))).isEmpty());
		GlobalUserInviteLinkMailed mailed = new GlobalUserInviteLinkMailed(EMAIL, 4);
		String answer = JSON.writeValueAsString(mailed);
		assertEquals(mailed, JSON.readValue(answer, GlobalUserInviteLinkMailed.class));
		assertEquals(Set.of("sentTo", "mailsLeft"), Set.copyOf(JSON.readTree(answer).propertyNames()));
		assertFalse(mailed.toString().contains(EMAIL));
		assertEquals(429, GlobalUserInviteRefusal.Reason.LINK_MAIL_LIMIT.status());
		assertEquals(GlobalUserInviteRefusal.Reason.LINK_MAIL_LIMIT,
				JSON.readValue("{\"reason\":\"LINK_MAIL_LIMIT\",\"message\":\"x\"}", GlobalUserInviteRefusal.class)
						.reason());
		assertFalse(GlobalUserInviteRefusal.Reason.LINK_MAIL_LIMIT.spendsTicket());
	}
}
