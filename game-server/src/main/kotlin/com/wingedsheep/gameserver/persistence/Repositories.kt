package com.wingedsheep.gameserver.persistence

import org.springframework.data.jdbc.repository.query.Modifying
import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.util.UUID

/**
 * Spring Data JDBC repositories. These beans only exist when accounts are enabled (the JDBC
 * auto-config is @ConditionalOnBean(DataSource), and the DataSource is only present then), so every
 * component that injects one is itself gated on `accounts.enabled`.
 */
interface UserRepository : CrudRepository<UserRow, UUID> {
    fun findByEmail(email: String): UserRow?
}

interface LoginTokenRepository : CrudRepository<LoginTokenRow, Long> {
    fun findByTokenHash(tokenHash: String): LoginTokenRow?
}

interface DeckRepository : CrudRepository<DeckRow, Long> {
    fun findByUserIdOrderByUpdatedAtDesc(userId: UUID): List<DeckRow>
    fun findByIdAndUserId(id: Long, userId: UUID): DeckRow?
    fun deleteByIdAndUserId(id: Long, userId: UUID): Int
}

interface CubeRepository : CrudRepository<CubeRow, Long> {
    fun findByUserIdOrderByUpdatedAtDesc(userId: UUID): List<CubeRow>
    fun findByIdAndUserId(id: Long, userId: UUID): CubeRow?
    fun deleteByIdAndUserId(id: Long, userId: UUID): Int
    fun findByShareCode(shareCode: String): CubeRow?
}

/** Saves match rows; every read goes through [com.wingedsheep.gameserver.stats.StatsQueryService]. */
interface MatchResultRepository : CrudRepository<MatchResultRow, Long>

interface AnteSpoilRepository : CrudRepository<AnteSpoilRow, Long> {
    fun findTop200ByUserIdOrderByCreatedAtDesc(userId: UUID): List<AnteSpoilRow>
}

interface TournamentRepository : CrudRepository<TournamentRow, Long> {
    /** The most recent row recorded for a lobby, if any — the upsert key for the lifecycle sink. */
    fun findFirstByLobbyIdOrderByIdDesc(lobbyId: String): TournamentRow?
}

/**
 * Friendships and pending friend requests. A friendship is symmetric once accepted, so most lookups
 * check both the requester and addressee columns.
 */
interface FriendshipRepository : CrudRepository<FriendshipRow, UUID> {
    fun findByRequesterIdOrAddresseeId(requesterId: UUID, addresseeId: UUID): List<FriendshipRow>

    @Query(
        """
        SELECT * FROM friendships
        WHERE (requester_id = :a AND addressee_id = :b)
           OR (requester_id = :b AND addressee_id = :a)
        LIMIT 1
        """
    )
    fun findPair(@Param("a") a: UUID, @Param("b") b: UUID): FriendshipRow?
}

/** Account blocks, looked up from both sides because a block's effects are mutual. */
interface UserBlockRepository : CrudRepository<UserBlockRow, UUID> {
    fun findByBlockerId(blockerId: UUID): List<UserBlockRow>
    fun findByBlockedId(blockedId: UUID): List<UserBlockRow>
    fun findByBlockerIdAndBlockedId(blockerId: UUID, blockedId: UUID): UserBlockRow?
}

/** Direct-message threads; an account's threads are found from either side of the pair. */
interface DmThreadRepository : CrudRepository<DmThreadRow, UUID> {
    fun findByUserLowAndUserHigh(userLow: UUID, userHigh: UUID): DmThreadRow?

    @Query("SELECT * FROM dm_threads WHERE user_low = :userId OR user_high = :userId ORDER BY last_message_at DESC LIMIT :limit")
    fun findRecentFor(@Param("userId") userId: UUID, @Param("limit") limit: Int): List<DmThreadRow>
}

/**
 * Messages in a thread. Each read is bounded below by the reader's clear marker, so a conversation
 * someone deleted stays deleted for them; a null bound uses the epoch.
 */
interface DmMessageRepository : CrudRepository<DmMessageRow, UUID> {
    @Query(
        """
        SELECT * FROM dm_messages
        WHERE thread_id = :threadId AND created_at > :after AND created_at < :before
        ORDER BY created_at DESC
        LIMIT :limit
        """,
    )
    fun findPage(
        @Param("threadId") threadId: UUID,
        @Param("after") after: Instant,
        @Param("before") before: Instant,
        @Param("limit") limit: Int,
    ): List<DmMessageRow>

    @Query("SELECT count(*) FROM dm_messages WHERE thread_id = :threadId AND sender_id = :senderId AND created_at > :after")
    fun countFromSince(
        @Param("threadId") threadId: UUID,
        @Param("senderId") senderId: UUID,
        @Param("after") after: Instant,
    ): Int
}

interface GameReplayRepository : CrudRepository<GameReplayRow, Long> {
    fun findByGameId(gameId: String): GameReplayRow?

    /**
     * Just the status of a stored replay. The in-progress flush asks this every few seconds for every
     * live game, so it must not load the row's large payload columns to find out.
     */
    @Query("SELECT status FROM game_replays WHERE game_id = :gameId")
    fun findStatusByGameId(@Param("gameId") gameId: String): String?

    /** In-flight recordings to resume after a restart — a handful of rows at most. */
    fun findByStatus(status: String): List<GameReplayRow>

    /**
     * Finished games this seat played in, newest first. Joins the seat index rather than scanning
     * the (large, gzipped) payload column.
     */
    @Query(
        """
        SELECT r.* FROM game_replays r
        JOIN game_replay_players p ON p.replay_id = r.id
        WHERE p.player_id = :playerId AND r.status = 'FINISHED'
        ORDER BY r.ended_at DESC
        LIMIT :limit
        """
    )
    fun findRecentForPlayer(@Param("playerId") playerId: String, @Param("limit") limit: Int): List<GameReplayRow>

    /**
     * Finished games a signed-in account played in, newest first. The seat index above is keyed by the
     * per-connection player id, which changes whenever the account reconnects with a fresh token (new
     * device, cleared storage, server restart) — so an account's own history is found through the
     * match records instead, which carry the account id.
     */
    @Query(
        """
        SELECT r.* FROM game_replays r
        WHERE r.status = 'FINISHED'
          AND r.game_id IN (
              SELECT mr.game_id FROM match_results mr
              JOIN match_participants mp ON mp.match_id = mr.id
              WHERE mp.user_id = :userId
          )
        ORDER BY r.ended_at DESC
        LIMIT :limit
        """
    )
    fun findRecentForUser(@Param("userId") userId: UUID, @Param("limit") limit: Int): List<GameReplayRow>

    /** Whether the account [userId] held a seat in [gameId] — the account half of the replay access check. */
    @Query(
        """
        SELECT EXISTS (
            SELECT 1 FROM match_results mr
            JOIN match_participants mp ON mp.match_id = mr.id
            WHERE mr.game_id = :gameId AND mp.user_id = :userId
        )
        """
    )
    fun isUserParticipant(@Param("userId") userId: UUID, @Param("gameId") gameId: String): Boolean

    /**
     * The in-progress flush write: only the columns that actually move.
     *
     * Deliberately *not* `save()`. A full aggregate write would name `pinned_cards` (and re-insert the
     * seat children) on every flush, and Postgres only keeps a TOASTed value's storage when an UPDATE
     * leaves that column alone — assigning identical bytes still rewrites it. Naming just the volatile
     * columns is what makes the pins genuinely write-once for the length of a game.
     */
    @Modifying
    @Query(
        """
        UPDATE game_replays
        SET data = :data,
            status = :status,
            resume_fingerprint = :resumeFingerprint,
            frame_count = :frameCount,
            ended_at = :endedAt,
            engine_version = :engineVersion
        WHERE game_id = :gameId
        """
    )
    fun updateRecording(
        @Param("gameId") gameId: String,
        @Param("data") data: String,
        @Param("status") status: String,
        @Param("resumeFingerprint") resumeFingerprint: String?,
        @Param("frameCount") frameCount: Int,
        @Param("endedAt") endedAt: Instant,
        @Param("engineVersion") engineVersion: String?,
    ): Int
}

interface UserRatingRepository : CrudRepository<UserRatingRow, Long> {
    fun findByUserIdAndMode(userId: UUID, mode: String): UserRatingRow?
    fun findByUserId(userId: UUID): List<UserRatingRow>
}

interface RatingHistoryRepository : CrudRepository<RatingHistoryRow, Long> {
    fun findByUserIdAndModeOrderByCreatedAtAsc(userId: UUID, mode: String): List<RatingHistoryRow>
}
