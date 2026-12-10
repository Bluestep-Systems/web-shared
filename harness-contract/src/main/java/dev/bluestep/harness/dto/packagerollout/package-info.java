/**
 * The harness's package-rollout operations (1.5.0, CU-1k5g91buutk): what web-global's gateway asks of web when a push
 * to a marketplace package repository could change the tenants that take the package. A tenant-free check of the pushed
 * tree; a per-namespace answer to who takes the package; and, per tenant and as the pushing global user, a test and an
 * apply of the manifest sets that run it with the package moved to the pushed commit.
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}. Nothing on this wire is absent: an optional value is a list of at most one,
 * and an answer with nothing to say carries an empty list.</p>
 *
 * <p>Not on this wire: the gateway's signing of its requests to web-global. It sits between the gateway and
 * web-global's app and never reaches web.</p>
 */
@NullMarked
package dev.bluestep.harness.dto.packagerollout;

import org.jspecify.annotations.NullMarked;
