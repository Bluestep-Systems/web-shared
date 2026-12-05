package dev.bluestep.tokens;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import dev.bluestep.global.dto.accesstoken.TokenOwner;
import dev.bluestep.global.dto.tenant.TenantKey;

/** A {@link TokenStore} in memory, for the flow tests: records the locks, the events and the touches it is asked for. */
class InMemoryTokenStore<O extends TokenOwner> implements TokenStore<O> {

	/** A stored row. */
	record Row<O extends TokenOwner>(IssuedToken<O> token, TokenHash hash) {}

	final Map<UUID, Row<O>> rows = new LinkedHashMap<>();
	final List<TokenEvent> events = new ArrayList<>();
	final List<O> locks = new ArrayList<>();
	final List<UUID> touched = new ArrayList<>();

	@Override
	public void lockLiveSet(O owner) {
		locks.add(owner);
	}

	@Override
	public int countLiveOwnedBy(O owner, Instant now) {
		return (int) rows.values().stream()
				.filter(row -> row.token().owner().equals(owner) && row.token().isLiveAt(now))
				.count();
	}

	@Override
	public boolean aliasTaken(O owner, TokenAlias alias) {
		return rows.values().stream()
				.anyMatch(row -> row.token().owner().equals(owner) && row.token().alias().equals(alias));
	}

	@Override
	public void insert(NewToken<O> token) {
		rows.put(token.id(), new Row<>(token.issued(), token.hash()));
	}

	@Override
	public void revoke(UUID id) {
		rows.remove(id);
	}

	@Override
	public Optional<IssuedToken<O>> findByHash(TokenHash hash) {
		return rows.values().stream().filter(row -> row.hash().equals(hash)).map(Row::token).findFirst();
	}

	@Override
	public Optional<IssuedToken<O>> findOwned(O owner, UUID id) {
		return Optional.ofNullable(rows.get(id)).map(Row::token).filter(token -> token.owner().equals(owner));
	}

	@Override
	public List<IssuedToken<O>> listOwned(O owner) {
		return rows.values().stream().map(Row::token).filter(token -> token.owner().equals(owner))
				.sorted(Comparator.comparing(IssuedToken<O>::createdAt).reversed()).toList();
	}

	@Override
	public void touchLastAccessed(UUID id, Instant at) {
		touched.add(id);
		Row<O> row = rows.get(id);
		IssuedToken<O> t = row.token();
		rows.put(id, new Row<>(new IssuedToken<>(t.id(), t.owner(), t.alias(), t.scopes(), t.createdAt(),
				t.expiresAt(), at), row.hash()));
	}

	@Override
	public void appendEvent(TokenEvent event) {
		events.add(event);
	}

	/** Puts a row straight in, bypassing the flow: an existing token. */
	IssuedToken<O> put(IssuedToken<O> token, TokenHash hash) {
		rows.put(token.id(), new Row<>(token, hash));
		return token;
	}

	/** One tenant's store. */
	static final class Tenant extends InMemoryTokenStore<TokenOwner.TenantUserOwner> implements TenantTokenStore {

		private final TenantKey tenant;

		Tenant(TenantKey tenant) {
			this.tenant = tenant;
		}

		@Override
		public TenantKey tenant() {
			return tenant;
		}

		@Override
		public int countLiveInTenant(Instant now) {
			return (int) rows.values().stream().filter(row -> row.token().isLiveAt(now)).count();
		}
	}
}
