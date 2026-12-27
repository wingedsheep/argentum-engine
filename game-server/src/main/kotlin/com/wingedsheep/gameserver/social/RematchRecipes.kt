package com.wingedsheep.gameserver.social

import com.wingedsheep.gameserver.lobby.CommanderVariant
import com.wingedsheep.ai.engine.deck.GeneratedDeck
import com.wingedsheep.gameserver.lobby.AiDeckSpec
import com.wingedsheep.gameserver.lobby.QuickGameLobby
import com.wingedsheep.gameserver.lobby.QuickGameLobbyPlayer
import com.wingedsheep.sdk.core.DeckFormat
import com.wingedsheep.sdk.model.EntityId
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

/**
 * Everything a quick lobby knew when its game started, so a rematch can be the same game again.
 *
 * Two kinds, because "the same decks" means two different things:
 *
 * - **Against a person** ([of]): the same settings and each seat's same deck *submission*. An empty
 *   list still means "roll me a random pool", so a Limited rematch deals fresh pools, as the first
 *   game did — both players asked for that.
 * - **Against the AI** ([ofVsAi]): the decks as actually *dealt*. [decks] pins every human seat's
 *   resolved deck and [aiDeck] the AI's, so Play Again replays the very same random pool or
 *   generated AI deck instead of rolling new ones.
 */
data class RematchRecipe(
    val format: DeckFormat?,
    val ranked: Boolean,
    val momirBasic: Boolean,
    val setCode: String?,
    val seats: List<QuickGameLobbyPlayer>,
    val recordedAt: Long = System.currentTimeMillis(),
    /** Whether the game was played for ante (CR 407). */
    val playingForAnte: Boolean = false,
    val commanderVariant: CommanderVariant = CommanderVariant.NONE,
    val freeMulligans: Int? = null,
    /** A vs-AI game: [seats] holds the one human seat, and the AI plays [aiDeck]. */
    val vsAi: Boolean = false,
    /** Each human seat's deck as dealt, by player id; empty means "resolve the submissions again". */
    val decks: Map<EntityId, GeneratedDeck> = emptyMap(),
    /** The AI seat's deck as dealt, for a [vsAi] recipe. */
    val aiDeck: GeneratedDeck? = null,
    /** What the host picked for the AI — kept for the art ([AiDeckSpec.Fixed.printings]). */
    val aiDeckSpec: AiDeckSpec = AiDeckSpec.Auto,
) {
    companion object {
        /** The recipe for a started [lobby], or null when it isn't a human 1v1 a rematch can replay. */
        fun of(lobby: QuickGameLobby): RematchRecipe? {
            if (lobby.vsAi || lobby.twoHeadedGiant || lobby.players.size != 2) return null
            if (lobby.players.any { it.isAi }) return null
            return RematchRecipe(
                format = lobby.format,
                ranked = lobby.ranked,
                momirBasic = lobby.momirBasic,
                setCode = lobby.setCode,
                seats = lobby.players.map { it.copy(ready = false) },
                playingForAnte = lobby.playingForAnte,
                commanderVariant = lobby.commanderVariant,
                freeMulligans = lobby.freeMulligans,
            )
        }

        /**
         * The recipe for a started vs-AI [lobby], with every deck pinned as dealt: [humanDecks] by
         * player id, [aiDeck] for the AI. [sharedRandomSet] becomes the replay's lobby set, so the
         * game reports the same set it did the first time. Null when it isn't a 1-human vs-AI lobby.
         */
        fun ofVsAi(
            lobby: QuickGameLobby,
            humanDecks: Map<EntityId, GeneratedDeck>,
            aiDeck: GeneratedDeck,
            sharedRandomSet: String,
        ): RematchRecipe? {
            if (!lobby.vsAi || lobby.twoHeadedGiant) return null
            val humans = lobby.players.filter { !it.isAi }
            if (humans.size != 1) return null
            return RematchRecipe(
                format = lobby.format,
                ranked = false,
                momirBasic = lobby.momirBasic,
                setCode = sharedRandomSet,
                seats = humans.map { it.copy(ready = false) },
                playingForAnte = lobby.playingForAnte,
                commanderVariant = lobby.commanderVariant,
                freeMulligans = lobby.freeMulligans,
                vsAi = true,
                decks = humanDecks,
                aiDeck = aiDeck,
                aiDeckSpec = lobby.aiDeckSpec,
            )
        }
    }
}

/**
 * Rematch recipes by game session id. Written by the quick lobby as its game starts, taken by
 * [PostGameService] when that game ends — or, for a vs-AI game, when its player presses Play Again
 * (which may be a while after the game ended, so those wait here until [sweep]). The two sides meet here rather than calling each other
 * because the lobby handler already sits below the post-game service in the dependency graph.
 */
@Component
class RematchRecipes {
    private val byGame = ConcurrentHashMap<String, RematchRecipe>()

    fun record(gameId: String, recipe: RematchRecipe) {
        byGame[gameId] = recipe
    }

    fun take(gameId: String): RematchRecipe? = byGame.remove(gameId)

    fun peek(gameId: String): RematchRecipe? = byGame[gameId]

    /** Put a recipe back after a replay that couldn't start, so Play Again can be tried again. */
    fun restore(gameId: String, recipe: RematchRecipe) {
        byGame.putIfAbsent(gameId, recipe)
    }

    /** A game that never reached game-over (server-side abandon) leaves its recipe behind. */
    @Scheduled(fixedDelay = SWEEP_MS, initialDelay = SWEEP_MS)
    fun sweep() {
        val cutoff = System.currentTimeMillis() - MAX_AGE_MS
        byGame.entries.removeIf { it.value.recordedAt < cutoff }
    }

    companion object {
        private const val SWEEP_MS = 30 * 60 * 1000L
        private const val MAX_AGE_MS = 12 * 60 * 60 * 1000L
    }
}
