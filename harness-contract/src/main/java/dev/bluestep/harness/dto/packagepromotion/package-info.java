/**
 * The harness's package-promotion operations (1.2.0, CU-1k5g91bu38u): web-global driving the promotion of a tenant
 * script to a marketplace package through the tenant's own web: prepare, assignAltIds, test, commit, finish, status.
 * Every request names the acting global user (R-78); web runs the operation as that user's account in the tenant.
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}. Nothing on this wire is absent: an answer with nothing to say carries an
 * empty list or an empty string.</p>
 */
@NullMarked
package dev.bluestep.harness.dto.packagepromotion;

import org.jspecify.annotations.NullMarked;
