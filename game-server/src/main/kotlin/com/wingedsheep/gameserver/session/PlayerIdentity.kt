package com.wingedsheep.gameserver.session

import com.wingedsheep.sdk.model.EntityId
import org.springframework.web.socket.WebSocketSession
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ScheduledFuture

/**
 * Stable player identity that survives WebSocket disconnects and reconnects.
 *
 * The token is a UUID that the client stores in localStorage, so every tab of one browser is the
 * same player. On connect, the client sends the token to re-associate with their existing identity.
 *
 * A player can have several tabs open at once, each on its own socket ([addTab]). One of them is the
 * *home* tab ([webSocketSession]): it follows the player's lobby, tournament and matchmaking. Any
 * number of others each show one game. Which socket plays which game is recorded on the game's own
 * seat ([GameSession.getPlayerSession]), and managed by
 * [com.wingedsheep.gameserver.handler.SeatConnections].
 */
class PlayerIdentity(
    val token: String = UUID.randomUUID().toString(),
    val playerId: EntityId,
    playerName: String,
    val isAi: Boolean = false,
    /** LLM model override for AI players, null otherwise. Persisted alongside the lobby. */
    val aiModelOverride: String? = null
) {
    /**
     * Display name shown to opponents and spectators. For a signed-in player this is the account's
     * profile display name — the server overwrites it whenever the account is (re)linked (see
     * `ConnectionHandler.linkAccount`), so the name set on the profile is authoritative for games.
     * Guests keep the name they connected with.
     */
    @Volatile
    var playerName: String = playerName

    /** Account id this identity is signed in as (from magic-link auth), or null for guest play. */
    @Volatile
    var userId: UUID? = null

    /** The account's preset avatar id (refreshed with [playerName] on link), or null. */
    @Volatile
    var avatar: String? = null

    /**
     * Connecting client's IP, captured at handshake. Admin-only (used for a geolocation estimate);
     * never sent to clients. Null for AI and when unavailable.
     */
    @Volatile
    var clientIp: String? = null

    /**
     * The home tab's socket — swapped on reconnect. Lobby, tournament and draft messages go here. Null
     * while no open tab is home, which can be true of a player who is online in a game tab.
     */
    @Volatile
    var webSocketSession: WebSocketSession? = null

    /** One open browser tab. [connectionId] is the client's own per-tab id; null for a client that sends none. */
    class Tab(val socket: WebSocketSession, val connectionId: String?)

    private val tabs = ConcurrentHashMap<String, Tab>()

    /** Guards moves of sockets between seats and the home role, and the timers that go with them. */
    val seatLock = Any()

    /** Keeps the lists of this player's games in order on the wire. Never taken inside [seatLock]. */
    val activeGamesLock = Any()

    fun addTab(socket: WebSocketSession, connectionId: String?) {
        tabs[socket.id] = Tab(socket, connectionId)
    }

    fun removeTab(socketId: String) {
        tabs.remove(socketId)
    }

    fun tabOf(socketId: String): Tab? = tabs[socketId]

    fun tabs(): List<Tab> = tabs.values.toList()

    /** Every socket this player can be reached on, the home tab included. */
    fun openSockets(): List<WebSocketSession> =
        (tabs.values.map { it.socket } + listOfNotNull(webSocketSession)).distinctBy { it.id }.filter { it.isOpen }

    private val games = LinkedHashSet<String>()

    /** The games this player holds a seat in, oldest first. May name one that has since ended. */
    val gameSessionIds: List<String> get() = synchronized(games) { games.toList() }

    /** The game joined most recently, or null. A player in several games has more: [gameSessionIds]. */
    val currentGameSessionId: String? get() = synchronized(games) { games.lastOrNull() }

    fun joinGame(gameSessionId: String) {
        synchronized(games) { games.add(gameSessionId) }
    }

    /** Only this game: a player who finishes one game keeps their seat in the others. */
    fun leaveGame(gameSessionId: String) {
        synchronized(games) { games.remove(gameSessionId) }
    }

    /** Games that play on without this player, whose seat a tab may still be watching from. */
    val watchedGameIds: MutableSet<String> = ConcurrentHashMap.newKeySet()

    /** Current lobby ID the player is in */
    @Volatile
    var currentLobbyId: String? = null

    /** Current quick-game lobby ID the player is in (separate from tournament lobbies). */
    @Volatile
    var currentQuickGameLobbyId: String? = null

    /** Current game session ID being spectated (if any) */
    @Volatile
    var currentSpectatingGameId: String? = null

    /** Scheduled disconnect cleanup task — cancelled on reconnect */
    @Volatile
    var disconnectTimer: ScheduledFuture<*>? = null

    /** A seat no tab is showing, which concedes at [expiresAt] (epoch millis) unless one opens it. */
    class AwayTimer(val task: ScheduledFuture<*>, val expiresAt: Long)

    /** Running [AwayTimer]s by game session id. */
    val awayTimers = ConcurrentHashMap<String, AwayTimer>()

    fun cancelAwayTimers() {
        awayTimers.keys.toList().forEach { awayTimers.remove(it)?.task?.cancel(false) }
    }

    /** Timestamp (epoch millis) when the disconnect timer expires */
    @Volatile
    var disconnectExpiresAt: Long? = null

    val isConnected: Boolean get() = isAi || openSockets().isNotEmpty()

    /** A session for a seat this player takes, on [socket] — [DetachedSocket] when no tab is showing it. */
    fun toPlayerSession(socket: WebSocketSession = webSocketSession ?: DetachedSocket): PlayerSession =
        PlayerSession(
            webSocketSession = socket,
            playerId = playerId,
            playerName = playerName,
            avatar = avatar,
        )
}
