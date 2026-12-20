package com.wingedsheep.gameserver.config

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * Configuration for the opt-in accounts / persistence / magic-link-auth subsystem.
 *
 * Everything here is dormant unless [enabled] is true (which also requires the DataSource + Flyway
 * auto-config to be un-excluded — see application.yml). When disabled, none of the account beans
 * load and the server behaves exactly as before: anonymous, in-memory, no database.
 */
@ConfigurationProperties(prefix = "accounts")
data class AccountsProperties(
    val enabled: Boolean = false,
    val auth: AuthProperties = AuthProperties(),
)

data class AuthProperties(
    /** HMAC-SHA256 secret for signing auth tokens. Blank => a random secret is generated at startup. */
    val secret: String = "",
    /** Lifetime of an issued auth token. */
    val tokenTtlHours: Long = 720,
    /** Lifetime of a single-use magic-link login token. */
    val loginTokenTtlMinutes: Long = 15,
    /** Public base URL the magic link points at (the web client's origin). */
    val baseUrl: String = "http://localhost:5173",
    /**
     * Extra full origins magic links may be minted against, chosen per request by its `Host` header —
     * for servers reachable under several names at once (a LAN hostname alongside the public door),
     * where a link aimed at the public origin can't complete a sign-in in the door the user actually
     * came through. A request whose Host matches an entry (compared host[:port]-wise, scheme
     * insensitive) gets its link minted against that entry instead of [baseUrl]; any other Host falls
     * back to [baseUrl]. Only these configured origins are ever honored — the Host header is
     * client-supplied, and trusting it unconditionally is the classic sign-in-link host-injection
     * footgun. Empty (default) keeps today's single-origin behavior. Example: `https://lan.example.com`.
     */
    val linkOrigins: List<String> = emptyList(),
    /** From address used on the magic-link email. */
    val fromEmail: String = "no-reply@wingedsheep.com",
)
