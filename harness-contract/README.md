# harness-contract

The wire shapes of web's harness (the port-8082 surface web-global calls, one tenant at a time): the DTOs under
`dev.bluestep.harness.dto`, the paths in `HarnessPaths`, and the samples both sides' tests read
(`HarnessWireSamples`, test fixtures). Its version is the harness's contract tag; `build.gradle` says what each version
added.

## The tenant GraphQL call (1.12.0)

`POST /harness/tenant-graphql/{tenantId}` (`HarnessTenantGraphQlRequest`) runs one GraphQL operation, sent as text, on
the tenant's own schema as the acting global user, seated through the tenant's own sign-in funnel. It is Console's
general as-the-user passthrough (the relay model ruling of 2026-12-21): the tenant's own permission checks are the
guard, so there is no registry of documents to review. web-global classifies the call from its own parse of the
document (query or mutation, for its step-up), stamps the origin (`CONSOLE`) itself, and sends both; web parses the
document again and refuses a call whose operation is of another type.

**One mutation field per call** (Brendan's ruling of 2026-12-21). A mutation runs exactly one root field, which the call
names in `mutationField` by its schema name (never an alias): a field that commits in a transaction of its own could
otherwise be kept while another field's failure rolled the rest back and the call was answered as if nothing were kept.
web-global refuses another count before forwarding; web refuses it, and a `mutationField` other than the field it finds,
with a bodyless `400`. Both count the same way:

- after following fragment spreads (each once) and inline fragments;
- by response key (the alias, else the name): one field written twice under one key is one, two aliases are two;
- not counting introspection fields (`__typename`), which change nothing, so `__typename` alone is refused;
- counting fields under `@skip`/`@include`, since whether they run depends on the variables and the count is decided
  from the text alone.
- requiring one response key and one schema name both: one key over two names is two fields.

`TenantGraphQlClassificationCases` (test fixtures) holds the cases both sides test.

The request refuses a property it does not know (a call is built for exactly this version); answers ignore them.

## The tenant relay registry (1.11.0, deprecated)

**Deprecated since 1.12.0**, with every type of `dev.bluestep.harness.relay`, `HarnessTenantRelayRequest` and
`HarnessRelayDocumentRef`: the tenant GraphQL call above replaces it. It stays published, and the rules below stand
for it, until web-global no longer links it (web never served the 1.11.0 relay); then it leaves in its own release. Add no document to it.

`src/main/resources/relay/` is the tenant relay's allow-list (harness-contract 1.11.0): every GraphQL document web may
run on a tenant for Console, as the acting global user. `relay-documents.yaml` classifies each one (kind, step-up
class, tiers, since) and pins its file's SHA-256; `HarnessRelayRegistry` loads it and fails closed on anything
incomplete, and `HarnessRelayRegistryGuardTest` holds each document to one operation of the right type, one top-level
mutation field per write (taking `$expectedVersion: Int!` in its arguments unless it creates), no introspection, and
no GraphQL text anywhere else in this module.

**Security review is required for every change under `relay/`.** This repository has no CODEOWNERS file, so the rule
is this paragraph: a pull request that adds or changes a relay document, or its classification, names a security
reviewer and is not merged without their approval. The reviewer checks:

- the kind and step-up class: `READ` is a query with step-up `NONE`; `WRITE` is a mutation with `WINDOW` (routine
  write) or `SPEND` (deletes, grants, script triggers and elevation, endpoints, domains, login settings, schema apply,
  Features);
- the tiers: `SUPER` (BlueStep super users), `RESELLER` (reseller super users, only their reseller's tenants);
- a `WRITE` reaching a mutation not listed before: that mutation's fetcher is read for internal elevation (one that
  loads as a super user for anything but answering about the caller) before it is listed;
- no secret-bearing field is selected (token material, stored-encrypted values, passwords);
- the document validates against web's schema (web's build test does this for the registry web is built with).

A document runs only on a call whose negotiated harness tag is at least its `since`; the handshake lists tags, never
document ids or hashes, so the tag is what names the documents a web carries. A document's text is therefore never
changed in place once released: a changed text is a new hash (a web built with the old one answers
`DOCUMENT_UNKNOWN`) and needs a new harness-contract version as its `since`, said in `build.gradle`.
