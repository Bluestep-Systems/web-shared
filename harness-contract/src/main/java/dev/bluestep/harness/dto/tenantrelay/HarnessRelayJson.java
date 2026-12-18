package dev.bluestep.harness.dto.tenantrelay;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

/**
 * The JSON values the tenant relay carries untyped (a request's {@code variables}, an answer's {@code data}): what
 * may be in them, how deep they may nest, and how big they are. This artifact binds no JSON itself, so a value is the
 * tree any Jackson binds a JSON object to: {@link Map} with {@link String} keys, {@link List}, {@link String},
 * {@link Boolean}, a number ({@link Integer}, {@link Long}, {@link Short}, {@link Byte}, {@link BigInteger},
 * {@link Double}, {@link Float}, {@link BigDecimal}; finite) and {@code null}. Anything else is not JSON and is refused.
 *
 * <p>The size is the value's length as compact JSON in UTF-8 with the shortest escapes (a quote, a backslash and
 * {@code \b \f \n \r \t} take two bytes, any other control character and an unpaired surrogate six), the measure
 * both sides apply to the caps.
 * A number counts as its {@code toString()}.</p>
 */
public final class HarnessRelayJson {

	/** How deep a value may nest: the outermost object is depth 1. */
	public static final int MAX_DEPTH = 32;

	private HarnessRelayJson() {
	}

	/**
	 * A deep, unmodifiable copy of a JSON object, keeping its key order and its {@code null} values (which
	 * {@link Map#copyOf} cannot hold: a GraphQL variable may be an explicit {@code null}).
	 *
	 * @param object the object
	 * @return the copy
	 * @throws IllegalArgumentException when the object holds anything that is not JSON, or nests deeper than
	 *                                  {@link #MAX_DEPTH}
	 */
	public static Map<String, @Nullable Object> copyObject(Map<String, ? extends @Nullable Object> object) {
		return copyMap(Objects.requireNonNull(object, "object"), 1);
	}

	/**
	 * The object's size, as compact JSON in UTF-8, counted only up to {@code limit}: a larger value answers a number
	 * above {@code limit} without being measured to the end.
	 *
	 * @param object the object, as {@link #copyObject} holds one
	 * @param limit  the size beyond which counting stops
	 * @return the size, or a number above {@code limit}
	 */
	public static long encodedSize(Map<String, ? extends @Nullable Object> object, long limit) {
		return new Meter(limit).value(object);
	}

	private static Map<String, @Nullable Object> copyMap(Map<?, ? extends @Nullable Object> map, int depth) {
		if (depth > MAX_DEPTH) {
			throw new IllegalArgumentException("JSON nests deeper than " + MAX_DEPTH);
		}
		Map<String, @Nullable Object> copy = new LinkedHashMap<>();
		for (Map.Entry<?, ? extends @Nullable Object> entry : map.entrySet()) {
			if (!(entry.getKey() instanceof String key)) {
				throw new IllegalArgumentException("a JSON object's key is a string");
			}
			copy.put(key, copyValue(entry.getValue(), depth));
		}
		return Collections.unmodifiableMap(copy);
	}

	private static List<@Nullable Object> copyList(List<? extends @Nullable Object> list, int depth) {
		if (depth > MAX_DEPTH) {
			throw new IllegalArgumentException("JSON nests deeper than " + MAX_DEPTH);
		}
		List<@Nullable Object> copy = new ArrayList<>(list.size());
		for (Object element : list) {
			copy.add(copyValue(element, depth));
		}
		return Collections.unmodifiableList(copy);
	}

	private static @Nullable Object copyValue(@Nullable Object value, int depth) {
		return switch (value) {
			case null -> null;
			case String text -> text;
			case Boolean flag -> flag;
			case Integer number -> number;
			case Long number -> number;
			case Short number -> number;
			case Byte number -> number;
			case BigInteger number -> number;
			case BigDecimal number -> number;
			case Double number when Double.isFinite(number) -> number;
			case Float number when Float.isFinite(number) -> number;
			case Map<?, ?> map -> copyMap(map, depth + 1);
			case List<?> list -> copyList(list, depth + 1);
			default -> throw new IllegalArgumentException("not a JSON value: " + value.getClass().getName());
		};
	}

	/** Counts compact JSON bytes, stopping once past the limit. */
	private static final class Meter {

		private final long limit;

		private long size;

		Meter(long limit) {
			this.limit = limit;
		}

		long value(@Nullable Object value) {
			add(value);
			return size;
		}

		private void add(@Nullable Object value) {
			if (size > limit) {
				return;
			}
			switch (value) {
				case null -> size += 4;
				case String text -> string(text);
				case Boolean flag -> size += flag ? 4 : 5;
				case Number number -> size += number.toString().length();
				case Map<?, ?> map -> {
					size += 2 + Math.max(0, map.size() - 1);
					for (Map.Entry<?, ?> entry : map.entrySet()) {
						string(String.valueOf(entry.getKey()));
						size += 1;
						add(entry.getValue());
						if (size > limit) {
							return;
						}
					}
				}
				case List<?> list -> {
					size += 2 + Math.max(0, list.size() - 1);
					for (Object element : list) {
						add(element);
						if (size > limit) {
							return;
						}
					}
				}
				default -> size += limit + 1;
			}
		}

		private void string(String text) {
			size += 2;
			for (int i = 0; i < text.length(); i++) {
				char c = text.charAt(i);
				if (c == '"' || c == '\\' || c == '\b' || c == '\f' || c == '\n' || c == '\r' || c == '\t') {
					size += 2;
				}
				else if (c < 0x20) {
					size += 6;
				}
				else if (c < 0x80) {
					size += 1;
				}
				else if (c < 0x800) {
					size += 2;
				}
				else if (Character.isHighSurrogate(c) && i + 1 < text.length()
					&& Character.isLowSurrogate(text.charAt(i + 1))) {
					size += 4;
					i++;
				}
				else if (Character.isSurrogate(c)) {
					// An unpaired surrogate has no UTF-8 form: Jackson writes it as a six-byte escape.
					size += 6;
				}
				else {
					size += 3;
				}
			}
		}
	}
}
