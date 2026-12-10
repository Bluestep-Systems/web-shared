package dev.bluestep.harness.dto.saveflow;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;

/**
 * One unit's own {@code saveFlow} setting (web's {@code SaveFlowConfig}): what the platform records about the unit's
 * saves, which saves, the limits it holds them to, and how long it keeps their history. Every part inherits on its
 * own, so "not set here" is spelled out rather than absent: {@code inheritsTrack}, an empty {@code scope}, an empty
 * limit, an empty {@code retentionDays}.
 *
 * <p>Two sets of rules, by where the setting travels. As a read answer ({@link HarnessUnitSaveFlow#own()}, validated
 * with the default group) it is held to its shape only: no nulls, at most one element where the list says so, flags
 * that agree with their lists. web tolerates a stored value outside its write bounds, so a read answer never fails
 * for one, nor for a repeated or unrecognised entry. As the body of a set request ({@link HarnessSetSaveFlowRequest},
 * whose {@code saveFlow} converts the default group to {@link Write}) it is also held to web's own write rules
 * ({@code SaveFlowConfig.validated}): retention from 1 to {@value #MAX_RETENTION_DAYS} days, limits and {@code slowMs}
 * of at least 1, no blank form id, no value named twice in {@code track}, the scope's outcomes or its forms, and no
 * unrecognised value. A client validating a set request with the default group so gets the write rules. web still
 * validates every write strictly, and refuses what it does not accept ({@link HarnessSetSaveFlowState#REFUSED}).</p>
 *
 * @param inheritsTrack whether {@code track} is left to the units above (the stored {@code track} is absent); true
 *                      leaves {@code track} empty
 * @param track         what to record, when set here; an empty list with {@code inheritsTrack} false records nothing,
 *                      and stops the inheritance
 * @param scope         at most one element, which saves to record; empty to leave the scope to the units above
 * @param control       the limits; each one empty to leave it to the units above
 * @param retentionDays at most one element, the days of history kept, from 1 to {@value #MAX_RETENTION_DAYS}; empty to
 *                      leave it to the units above (web's default is 30)
 */
public record HarnessSaveFlowConfig(
		boolean inheritsTrack,
		@NotNull List<@NotNull HarnessSaveFlowTrack> track,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessSaveFlowScope> scope,
		@NotNull @Valid HarnessSaveFlowControl control,
		@NotNull @Size(max = 1) List<@NotNull @Min(value = 1, groups = Write.class)
			@Max(value = MAX_RETENTION_DAYS, groups = Write.class) Integer> retentionDays) {

	/**
	 * The validation group of a setting that is about to be written: everything the default group checks, plus web's
	 * write bounds and its refusal of repeated and unrecognised values. {@link HarnessSetSaveFlowRequest#saveFlow()}
	 * converts the default group to it, so a client never names it; a read answer, validated with the default group
	 * alone, is never held to it.
	 */
	public interface Write extends Default {
	}

	/** The most days of history a unit may keep (web's {@code SaveFlowConfig.MAX_RETENTION_DAYS}). */
	public static final int MAX_RETENTION_DAYS = 180;

	/** A setting with nothing set here: every part left to the units above. */
	public static final HarnessSaveFlowConfig INHERIT_ALL = new HarnessSaveFlowConfig(true, List.of(), List.of(),
		HarnessSaveFlowControl.NONE, List.of());

	/** Requires every component, and copies the lists so a setting cannot change once built. */
	public HarnessSaveFlowConfig {
		track = List.copyOf(Objects.requireNonNull(track, "track"));
		scope = List.copyOf(Objects.requireNonNull(scope, "scope"));
		Objects.requireNonNull(control, "control");
		retentionDays = List.copyOf(Objects.requireNonNull(retentionDays, "retentionDays"));
	}

	/**
	 * No track values listed with {@code inheritsTrack}.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether {@code track} agrees with {@code inheritsTrack}
	 */
	@JsonIgnore
	@AssertTrue(message = "inheritsTrack lists no track values")
	public boolean isTrackConsistentWithInherits() {
		return !inheritsTrack || track.isEmpty();
	}

	/**
	 * No track value named twice and none unrecognised, as web refuses on a write ({@link Write} group only).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether {@code track} holds each known value at most once
	 */
	@JsonIgnore
	@AssertTrue(groups = Write.class, message = "track names a value more than once, or one this contract does not know")
	public boolean isTrackKnownAndDistinct() {
		return track.stream().distinct().count() == track.size() && !track.contains(HarnessSaveFlowTrack.UNKNOWN);
	}
}
