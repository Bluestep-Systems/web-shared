package dev.bluestep.global.dto.tenantprovisioning;

/**
 * The disk-space measurement behind the preflight's {@code DISK_SPACE} check (6.38.0), in bytes, of the destination's
 * database volume. The copy is refused when need, other copies and reserve together exceed what is free.
 *
 * @param needBytes        the most this copy could need
 * @param otherCopiesBytes what copies already running into the volume could still need
 * @param reserveBytes     what is kept free
 * @param freeBytes        the volume's free space now
 * @param totalBytes       the volume's size
 */
public record TenantProvisioningDiskSpace(long needBytes, long otherCopiesBytes, long reserveBytes, long freeBytes,
		long totalBytes) {
}
