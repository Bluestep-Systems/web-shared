package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import dev.bluestep.harness.dto.tenantprovisioning.HarnessResellerKey;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Who a repositories write runs for: the global user web-global authenticated (by its key, as save flow's and the
 * package operations' writes carry it), with the role and reseller the gateway's scope check held them to, so web's
 * record of the write names the real person and how they came to it. The gateway has already re-derived their scope
 * from the Console organization id; web records these facts and grants nothing on them. Since 1.11.0 also the actor of
 * the tenant relay ({@code dev.bluestep.harness.dto.tenantrelay.HarnessTenantRelayRequest}), where web additionally
 * checks the role against the relayed document's tiers.
 *
 * @param user     the global user, by web-global's key (222222, n)
 * @param role     how they reach the tenant; never UNKNOWN in a request
 * @param reseller one element exactly for {@link HarnessRepositoryActorRole#RESELLER}: their reseller, whose tenants
 *                 they manage; empty for a super user
 */
public record HarnessRepositoryActor(
		@NotNull @Valid HarnessActingUser user,
		@NotNull HarnessRepositoryActorRole role,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessResellerKey> reseller) {

	/** Requires every component, and copies the list so an actor cannot change once built. */
	public HarnessRepositoryActor {
		Objects.requireNonNull(user, "user");
		Objects.requireNonNull(role, "role");
		reseller = List.copyOf(Objects.requireNonNull(reseller, "reseller"));
	}

	/**
	 * A BlueStep super user.
	 *
	 * @param user the global user
	 * @return the actor
	 */
	public static HarnessRepositoryActor superUser(HarnessActingUser user) {
		return new HarnessRepositoryActor(user, HarnessRepositoryActorRole.SUPER, List.of());
	}

	/**
	 * A reseller super user.
	 *
	 * @param user     the global user
	 * @param reseller their reseller
	 * @return the actor
	 */
	public static HarnessRepositoryActor resellerUser(HarnessActingUser user, HarnessResellerKey reseller) {
		return new HarnessRepositoryActor(user, HarnessRepositoryActorRole.RESELLER, List.of(reseller));
	}

	/**
	 * A known role, and a reseller exactly for a reseller super user.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the role and reseller agree
	 */
	@JsonIgnore
	@AssertTrue(message = "a known role, with a reseller exactly for a reseller user")
	public boolean isRoleConsistent() {
		return role != HarnessRepositoryActorRole.UNKNOWN
			&& reseller.isEmpty() == (role == HarnessRepositoryActorRole.SUPER)
			&& user.userClassid() == HarnessActingUser.GLOBAL_USER_CLASSID
			&& reseller.stream().allMatch(key -> key.classid() == HarnessResellerKey.RESELLER_CLASSID);
	}
}
