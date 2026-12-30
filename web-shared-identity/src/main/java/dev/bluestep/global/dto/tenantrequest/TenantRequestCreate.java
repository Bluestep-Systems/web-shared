package dev.bluestep.global.dto.tenantrequest;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * {@code POST /tenant-requests/mine} (6.64.0, 201): the acting account asks for a tenant. Answers the
 * {@link TenantRequestView}.
 *
 * <p>No bean-validation limits here: web-global trims and checks each answer, so a missing or long one is a
 * {@link TenantRequestRefusal.Reason#INVALID_REQUEST} that names its field, and not a bare 400.
 * {@link #toString()} prints nothing the person typed.</p>
 *
 * @param name          the company or community name, at most {@value #MAX_NAME} characters
 * @param startingPoint what the tenant starts from
 * @param templateId    the template, required exactly for {@link TenantStartingPoint#TEMPLATE}
 * @param useFor        what it will be used for; required unless {@link TenantStartingPoint#NOT_SURE}
 * @param companyDoes   what the company does; required for {@link TenantStartingPoint#NOT_SURE}
 * @param helpWith      what BlueStep should help with; required for {@link TenantStartingPoint#NOT_SURE}
 * @param note          anything else
 */
public record TenantRequestCreate(@Nullable String name, TenantStartingPoint startingPoint,
		@Nullable String templateId, @Nullable String useFor, @Nullable String companyDoes, @Nullable String helpWith,
		@Nullable String note) {

	/** The longest name: a tenant's own limit ({@code TenantProvisioningProfile.MAX_NAME}). */
	public static final int MAX_NAME = 100;

	/** The longest answer, note or decline reason. */
	public static final int MAX_TEXT = 2000;

	/** An omitted starting point binds to null whatever the null-marking says; read as UNKNOWN. */
	public TenantRequestCreate {
		startingPoint = startingPoint == null ? TenantStartingPoint.UNKNOWN : startingPoint;
	}

	/** {@link #name}, as an {@code Optional}. */
	public Optional<String> optName() {
		return Optional.ofNullable(name);
	}

	/** {@link #templateId}, as an {@code Optional}. */
	public Optional<String> optTemplateId() {
		return Optional.ofNullable(templateId);
	}

	/** {@link #useFor}, as an {@code Optional}. */
	public Optional<String> optUseFor() {
		return Optional.ofNullable(useFor);
	}

	/** {@link #companyDoes}, as an {@code Optional}. */
	public Optional<String> optCompanyDoes() {
		return Optional.ofNullable(companyDoes);
	}

	/** {@link #helpWith}, as an {@code Optional}. */
	public Optional<String> optHelpWith() {
		return Optional.ofNullable(helpWith);
	}

	/** {@link #note}, as an {@code Optional}. */
	public Optional<String> optNote() {
		return Optional.ofNullable(note);
	}

	/** The starting point only: what the person typed is never logged. */
	@Override
	public String toString() {
		return "TenantRequestCreate[name=<redacted>, startingPoint=" + startingPoint + ", templateId=<redacted>"
				+ ", useFor=<redacted>, companyDoes=<redacted>, helpWith=<redacted>, note=<redacted>]";
	}
}
