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

/** The 6.23.0 invitation shapes. Every fixture is fictional. */
@DisplayName("6.23.0 global-user invitation shapes")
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
			GlobalUserInviteRefusal.Reason.INVITE_EXPIRED, GlobalUserInviteRefusal.Reason.INVITE_LOCKED);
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
}
