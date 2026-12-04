package dev.bluestep.global.dto.globaluserinvite;

import java.util.List;
import java.util.Objects;

/**
 * Which of the organizations asked about can take the organization-administrator grant now (6.23.0): those whose
 * tenant's web was known, within a short cache, to serve it. Any other id asked about, an unknown one included, cannot.
 *
 * @param available the tenant ids that can, in the order asked, without repeats
 */
public record AdministratorGrantAvailability(List<String> available) {

	/** Copies the ids. */
	public AdministratorGrantAvailability {
		Objects.requireNonNull(available, "available");
		available = List.copyOf(available);
	}
}
