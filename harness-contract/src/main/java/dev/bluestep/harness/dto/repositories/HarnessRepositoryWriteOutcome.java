package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code POST .../create}, {@code .../update} and {@code .../delete}. {@code 200} for a valid id and a
 * body that binds and validates, whatever came of the write; {@code 400} otherwise; {@code Cache-Control: no-store}.
 *
 * <p>Writes are checked first: {@code REFUSED} means nothing was written, for every refusal except
 * {@code FORGE_UNAVAILABLE}. That one means the outcome is unknown and the caller re-reads the repository: web answers
 * it for a forge failure after any write began (a rename that succeeded before a branch move timed out cannot be
 * undone, and a single write that timed out after the forge applied it is unknown too). A {@code CHANGED} update made
 * every change it asked for; {@code UNCHANGED} and the absent states wrote nothing.</p>
 *
 * <p>State and content agree: {@code CHANGED} and {@code UNCHANGED} carry no refusal, and the repository as it now is
 * (create, update) or none (delete); {@code REFUSED} carries one refusal and no repository; the absent states carry
 * nothing. web records a {@code CHANGED} write with its actor; the gateway audits it under {@code REPOSITORIES}.</p>
 *
 * @param tenant     the tenant asked about, {@code U<number>}
 * @param state      what came of the write; UNKNOWN only as a reader's binding of a newer one
 * @param repository at most one element, the general repository after the write
 * @param refusal    one element with {@code REFUSED}, why
 */
public record HarnessRepositoryWriteOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRepositoryWriteState state,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessRepository> repository,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessRepositoryRefusal> refusal) {

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessRepositoryWriteOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		repository = List.copyOf(Objects.requireNonNull(repository, "repository"));
		refusal = List.copyOf(Objects.requireNonNull(refusal, "refusal"));
	}

	/**
	 * A refused write.
	 *
	 * @param tenant  the tenant asked about
	 * @param refusal why
	 * @return the answer
	 */
	public static HarnessRepositoryWriteOutcome refused(String tenant, HarnessRepositoryRefusal refusal) {
		return new HarnessRepositoryWriteOutcome(tenant, HarnessRepositoryWriteState.REFUSED, List.of(), List.of(refusal));
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the outcome's content must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case CHANGED, UNCHANGED -> refusal.isEmpty() && repository.stream()
				.allMatch(r -> r.kind() == HarnessRepositoryKind.GENERAL);
			case REFUSED -> refusal.size() == 1 && repository.isEmpty();
			case TENANT_ABSENT, NOT_FOUND -> refusal.isEmpty() && repository.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
