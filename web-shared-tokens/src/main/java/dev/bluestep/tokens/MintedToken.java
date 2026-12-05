package dev.bluestep.tokens;

import dev.bluestep.global.dto.accesstoken.TokenOwner;

/**
 * A token just minted: the raw secret, handed to its owner this once and never again, and the token as stored.
 *
 * @param raw   the secret ({@link RawToken#toString()} redacts it)
 * @param token what was stored
 * @param <O>   the owner's type
 */
public record MintedToken<O extends TokenOwner>(RawToken raw, IssuedToken<O> token) {
}
