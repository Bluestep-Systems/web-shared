package dev.bluestep.harness.dto.packagepromotion;

import jakarta.validation.constraints.Positive;

/**
 * A tenant object by key, as web holds it: the script being promoted, or an object of its promotion closure.
 *
 * @param classid the object's class id
 * @param seqnum  the object's sequence number in the tenant
 */
public record HarnessObjectRef(@Positive long classid, @Positive long seqnum) {
}
