package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * One file's content as text, for Console's viewer. Its bytes never travel in JSON: the blob operation streams them.
 *
 * @param path   the path the request named, echoed, so held to the request rule
 *               ({@link HarnessRepositoryRules#PATH_PATTERN})
 * @param size   the blob's size in bytes
 * @param text   one element exactly when the file is text and at most {@value #MAX_TEXT_BYTES} bytes: its content,
 *               decoded as UTF-8; empty otherwise
 * @param binary whether web will not show it as text: it holds a NUL byte, or is not valid UTF-8
 */
public record HarnessRepositoryFile(
		@NotNull @Pattern(regexp = HarnessRepositoryRules.PATH_PATTERN) String path,
		@PositiveOrZero long size,
		@NotNull @Size(max = 1) List<@NotNull @Size(max = MAX_TEXT_CHARS) String> text,
		boolean binary) {

	/**
	 * The largest file Console shows as text, in bytes of the blob: 1 MB. web decodes a blob as text only when its
	 * {@code size} is at most this, and never cuts one: a larger file travels with no text. The gateway holds the same
	 * byte bound.
	 */
	public static final int MAX_TEXT_BYTES = 1_000_000;

	/**
	 * The longest {@code text}, in Java {@code char}s (UTF-16 code units), as Bean Validation counts a string. It equals
	 * {@link #MAX_TEXT_BYTES} because decoding UTF-8 never yields more code units than bytes (a 4-byte sequence becomes
	 * 2), so a text within the byte bound is always within this one.
	 */
	public static final int MAX_TEXT_CHARS = MAX_TEXT_BYTES;

	/** Requires every component, and copies the list so a file cannot change once built. */
	public HarnessRepositoryFile {
		Objects.requireNonNull(path, "path");
		text = List.copyOf(Objects.requireNonNull(text, "text"));
	}

	/**
	 * Text travels exactly for a text file within the limit.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether {@code text} is present exactly when not binary and at most {@value #MAX_TEXT_BYTES} bytes
	 */
	@JsonIgnore
	@AssertTrue(message = "text travels exactly for a text file within the limit")
	public boolean isTextConsistent() {
		return text.isEmpty() == (binary || size > MAX_TEXT_BYTES);
	}
}
