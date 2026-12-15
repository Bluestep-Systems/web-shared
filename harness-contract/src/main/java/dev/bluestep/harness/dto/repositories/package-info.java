/**
 * The harness's repositories operations (CU-1k5g91bv3nv, Console Repositories): web-global, for BlueStep super users
 * and reseller super users in Console, reading a tenant's BlueStep Git (forge) repositories joined to the tenant's
 * records, and managing its general repositories, through the tenant's own web, under {@code /harness/repositories/{tenantId}/}.
 *
 * <p>Reads: per-kind counts ({@code GET segments}, {@link dev.bluestep.harness.dto.repositories.HarnessRepositorySegments}),
 * one kind's repositories ({@code POST list}, {@link dev.bluestep.harness.dto.repositories.HarnessRepositoryListRequest}
 * to {@link dev.bluestep.harness.dto.repositories.HarnessRepositoryPage}), a repository's tree at a ref
 * ({@code POST tree}, {@link dev.bluestep.harness.dto.repositories.HarnessRepositoryTreeRequest} to
 * {@link dev.bluestep.harness.dto.repositories.HarnessRepositoryTree}), one file as text
 * ({@code POST file}, {@link dev.bluestep.harness.dto.repositories.HarnessRepositoryFileRequest} to
 * {@link dev.bluestep.harness.dto.repositories.HarnessRepositoryFileLookup}) and the same file's raw bytes, streamed
 * ({@code POST blob}, the same request; never JSON).</p>
 *
 * <p>Writes, each as the acting global user ({@link dev.bluestep.harness.dto.repositories.HarnessRepositoryActor}, with
 * their role and reseller, for the audit): create, update (rename and/or move the default branch) and delete a general
 * repository, deploy one as a GitSite ({@code POST create}, {@code update}, {@code delete}, {@code deploy-gitsite}), and
 * (1.9.0) create a general repository and a GitSite deploying from it together ({@code POST create-custom-app},
 * {@link dev.bluestep.harness.dto.repositories.HarnessCreateCustomAppRequest}), and (1.10.0) delete one with its domains and
 * repository ({@code POST delete-custom-app},
 * {@link dev.bluestep.harness.dto.repositories.HarnessDeleteCustomAppRequest}). A site a write makes is made as the
 * tenant's own primary administrator, never as the actor, who is recorded only in web's audit line.
 * Each answers a state and at most one refusal, whose code maps onto a Console refusal
 * ({@link dev.bluestep.harness.dto.repositories.HarnessRepositoryRefusalCode#consoleCode()},
 * {@link dev.bluestep.harness.dto.repositories.HarnessRepositoryRefusalCode#reason()}).</p>
 *
 * <p><b>Addressing.</b> A caller never names a schema or a forge org. The tenant is the path's, which web-global derives
 * from the Console organization id after re-deriving the caller's scope on every call; the org is web's to derive from
 * that tenant and the repository's kind. A repository is named either by a general repository's name (writes) or by a
 * {@link dev.bluestep.harness.dto.repositories.HarnessRepositoryId} that web minted in a list answer: a kind and one
 * forge-safe path segment, never a tenant, schema or org. web answers {@code NOT_FOUND} for an id its own listing of
 * that tenant and kind would not carry, so an id copied from another tenant addresses at most a repository of the same
 * name in the path's tenant, which the caller's scope already holds.</p>
 *
 * <p>No row, id or read reaches the fleet-wide marketplace org: a {@code MARKETPLACE}-mode script's row is about its
 * tenant's own {@code -system} repository, never the package repository it runs from.</p>
 *
 * <p><b>Validation</b> is shared code: {@link dev.bluestep.harness.dto.repositories.HarnessRepositoryRules} holds web's
 * rules for shas, refs, paths, general repository names and ids, which the request records apply as Bean Validation
 * constraints and both sides may call directly. Answers carry what the forge and git hold under looser display rules
 * (a path with a CR in it, a branch named {@code fix#12}): such a value lists, but a request may not name it.</p>
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}. Nothing on this wire is absent: a value that may be missing is a list of
 * at most one element.</p>
 */
@NullMarked
package dev.bluestep.harness.dto.repositories;

import org.jspecify.annotations.NullMarked;
