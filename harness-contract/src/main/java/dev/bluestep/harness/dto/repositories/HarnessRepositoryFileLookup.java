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
 * web's answer to {@code POST /harness/repositories/{tenantId}/file}. {@code 200} for a valid id and body, whatever web
 * found; {@code 400} otherwise; {@code Cache-Control: no-store}.
 *
 * <p>The same body's {@code POST .../blob} answers the raw bytes instead: {@code 200} with
 * {@code Content-Type: application/octet-stream}, {@code Content-Length}, {@code X-Content-Type-Options: nosniff} and
 * {@code Cache-Control: no-store}; {@code 404} where this answer would be {@code TENANT_ABSENT} or {@code NOT_FOUND};
 * {@code 503} where it would be {@code FORGE_UNAVAILABLE}; {@code 413} for a blob over {@value #MAX_BLOB_BYTES} bytes.
 * The gateway serves them to the browser with {@code Content-Disposition: attachment} and {@code nosniff}, refuses to
 * relay more than {@value #MAX_BLOB_BYTES} bytes, and takes the file name from the path's last segment with Unicode
 * format characters (category Cf: U+202E, U+200B, U+FEFF and the like) and control characters stripped, encoded as
 * RFC 6266 {@code filename*}.</p>
 *
 * <p>State and content agree: only {@code FOUND} carries the file. States sent: {@code FOUND}, {@code TENANT_ABSENT},
 * {@code NOT_FOUND} (no such repository or blob, or an id web's listing would not carry), {@code FORGE_UNAVAILABLE}.</p>
 *
 * @param tenant the tenant asked about, {@code U<number>}
 * @param state  what web found; UNKNOWN only as a reader's binding of a newer one
 * @param file   one element with {@code FOUND}, the file
 */
public record HarnessRepositoryFileLookup(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRepositoryReadState state,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessRepositoryFile> file) {

	/**
	 * The largest blob the blob operation serves, in bytes: the forge's API limit (Forgejo's {@code [api]
	 * DEFAULT_MAX_BLOB_SIZE}, 10 MiB, which BlueStep's forge leaves at its default). Over it the forge returns no
	 * content (web's {@code BlobTooLargeException}), and web answers {@code 413}. Clone the repository for such a file.
	 */
	public static final long MAX_BLOB_BYTES = 10_485_760L;

	/** Requires every component, and copies the list so an answer cannot change once built. */
	public HarnessRepositoryFileLookup {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		file = List.copyOf(Objects.requireNonNull(file, "file"));
	}

	/**
	 * An answer with no file, for a state that carries none.
	 *
	 * @param tenant the tenant asked about
	 * @param state  the state
	 * @return the answer
	 */
	public static HarnessRepositoryFileLookup without(String tenant, HarnessRepositoryReadState state) {
		return new HarnessRepositoryFileLookup(tenant, state, List.of());
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the file must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case FOUND -> file.size() == 1;
			case TENANT_ABSENT, NOT_FOUND, FORGE_UNAVAILABLE, CURSOR_INVALID -> file.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
