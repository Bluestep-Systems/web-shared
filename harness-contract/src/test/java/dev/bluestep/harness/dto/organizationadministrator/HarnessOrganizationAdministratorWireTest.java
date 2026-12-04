package dev.bluestep.harness.dto.organizationadministrator;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;

import dev.bluestep.harness.testing.HarnessWireSamples;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The 1.1.0 organization-administrator grant under Jackson 3: the shared samples bind, the records write exactly the
 * samples, a state binds by exact name only, and the body's key is held to a global user's.
 */
class HarnessOrganizationAdministratorWireTest {

	static final JsonMapper MAPPER = JsonMapper.builder().build();

	static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
		.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	static JsonNode tree(String json) {
		return MAPPER.readTree(json);
	}

	@Test
	void theGrantSampleBindsAndIsExactlyWhatTheRecordWrites() {
		HarnessOrganizationAdministratorGrant grant = new HarnessOrganizationAdministratorGrant(222_222L, 4242L);
		assertThat(MAPPER.readValue(HarnessWireSamples.ORGANIZATION_ADMINISTRATOR_GRANT.json(),
			HarnessOrganizationAdministratorGrant.class)).isEqualTo(grant);
		assertThat(tree(MAPPER.writeValueAsString(grant)))
			.isEqualTo(tree(HarnessWireSamples.ORGANIZATION_ADMINISTRATOR_GRANT.json()));
		assertThat(grant.tenantSeqnum()).isEqualTo(-4242L);
	}

	@Test
	void theAnswerSamplesBindAndRoundTrip() {
		for (var sample : List.of(
				new Object[] {HarnessWireSamples.ORGANIZATION_ADMINISTRATOR_GRANTED, "U9000000000001",
					HarnessAdministratorGrantState.GRANTED},
				new Object[] {HarnessWireSamples.ORGANIZATION_ADMINISTRATOR_ALREADY, "U9000000000001",
					HarnessAdministratorGrantState.ALREADY_ADMINISTRATOR},
				new Object[] {HarnessWireSamples.ORGANIZATION_ADMINISTRATOR_TENANT_ABSENT, "U9000000000002",
					HarnessAdministratorGrantState.TENANT_ABSENT})) {
			HarnessWireSamples wire = (HarnessWireSamples) sample[0];
			HarnessOrganizationAdministratorGranted expected = new HarnessOrganizationAdministratorGranted(
				(String) sample[1], (HarnessAdministratorGrantState) sample[2]);
			assertThat(MAPPER.readValue(wire.json(), HarnessOrganizationAdministratorGranted.class)).isEqualTo(expected);
			assertThat(tree(MAPPER.writeValueAsString(expected))).isEqualTo(tree(wire.json()));
			assertThat(VALIDATOR.validate(expected)).isEmpty();
		}
	}

	@Test
	void theWireCarriesExactlyTheseKeys() {
		assertThat(tree(MAPPER.writeValueAsString(new HarnessOrganizationAdministratorGrant(222_222L, 1L)))
			.propertyNames()).containsExactlyInAnyOrder("userClassid", "userSeqnum");
		assertThat(tree(MAPPER.writeValueAsString(new HarnessOrganizationAdministratorGranted("U1",
			HarnessAdministratorGrantState.GRANTED))).propertyNames()).containsExactlyInAnyOrder("tenant", "state");
	}

	@Test
	void aStateBindsByExactNameOnly() {
		for (String state : List.of("1", "granted", " GRANTED", "", "REVOKED")) {
			assertThat(MAPPER.readValue("{\"tenant\":\"U1\",\"state\":\"" + state + "\"}",
				HarnessOrganizationAdministratorGranted.class).state()).as(state)
				.isEqualTo(HarnessAdministratorGrantState.UNKNOWN);
		}
		assertThat(HarnessAdministratorGrantState.UNKNOWN.holds()).isFalse();
		assertThat(HarnessAdministratorGrantState.TENANT_ABSENT.holds()).isFalse();
		assertThat(HarnessAdministratorGrantState.GRANTED.holds()).isTrue();
		assertThat(HarnessAdministratorGrantState.ALREADY_ADMINISTRATOR.holds()).isTrue();
	}

	@Test
	void aKeyThatIsNoGlobalUsersIsInvalid() {
		assertThat(VALIDATOR.validate(new HarnessOrganizationAdministratorGrant(222_222L, 0L))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessOrganizationAdministratorGrant(222_222L, -5L))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessOrganizationAdministratorGrant(222_222L, 5L))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessOrganizationAdministratorGranted("u1",
			HarnessAdministratorGrantState.GRANTED))).isNotEmpty();
	}
}
