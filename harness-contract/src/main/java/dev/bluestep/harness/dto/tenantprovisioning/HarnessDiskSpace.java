package dev.bluestep.harness.dto.tenantprovisioning;

import jakarta.validation.constraints.PositiveOrZero;

/**
 * The disk-space measurement behind the preflight's {@code DISK_SPACE} check (1.3.0), in bytes, of the destination's
 * database volume. The copy is refused when {@code needBytes + otherCopiesBytes + reserveBytes > freeBytes}.
 *
 * @param needBytes        the most this copy could need: the whole source, its files included
 * @param otherCopiesBytes what copies already running into this volume could still need
 * @param reserveBytes     what is kept free: the larger of 20 GiB, a tenth of the volume, and {@code max_wal_size}
 * @param freeBytes        the volume's free space now
 * @param totalBytes       the volume's size
 */
public record HarnessDiskSpace(
		@PositiveOrZero long needBytes,
		@PositiveOrZero long otherCopiesBytes,
		@PositiveOrZero long reserveBytes,
		@PositiveOrZero long freeBytes,
		@PositiveOrZero long totalBytes) {
}
