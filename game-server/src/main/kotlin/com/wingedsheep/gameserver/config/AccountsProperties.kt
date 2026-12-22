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
     * Extra origins (e.g. `https://lan.example.com`) for servers reachable under several names. A login
     * request whose `Host` matches an entry gets its link on that origin instead of [baseUrl], because
     * the session is stored in the localStorage of whichever origin the link opens.
     *
     * `Host` is client-supplied: anyone can request a link for any address on any origin listed here,
     * so list only origins you control.
     */
    val linkOrigins: List<String> = emptyList(),
    /** From address used on the magic-link email. */
    val fromEmail: String = "no-reply@wingedsheep.com",
)
