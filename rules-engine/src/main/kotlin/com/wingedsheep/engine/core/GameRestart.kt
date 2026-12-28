package com.wingedsheep.engine.core

import com.wingedsheep.engine.state.components.player.DraftNotesComponent
import com.wingedsheep.sdk.model.ConspiracyChoice
import com.wingedsheep.sdk.model.DraftSetup
import com.wingedsheep.sdk.model.DraftNotes
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.CommanderRegistryComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.CopyOfComponent
import com.wingedsheep.engine.state.components.identity.DoubleFacedComponent
import com.wingedsheep.engine.state.components.identity.EmblemSourceComponent
import com.wingedsheep.engine.state.components.identity.MeldedComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.identity.TeamComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.identity.VanguardAvatarComponent
import com.wingedsheep.engine.state.components.player.AttemptedDrawFromEmptyLibraryComponent
import com.wingedsheep.engine.state.components.player.LandDropsComponent
import com.wingedsheep.engine.state.components.player.HotseatControlComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.player.MulliganStateComponent
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.engine.state.components.player.PlayerTurnsTakenComponent
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CardNamePool
import kotlinx.serialization.Serializable

/**
 * A resolved "restart the game" effect (CR 728), waiting for its resolution to finish. Recorded by
 * the `RestartGameExecutor` and carried out by the settle boundary through [GameRestarter], the same
 * way "end the turn" waits for its resolution before running (see [Settler]).
 *
 * @property startingPlayerId the controller of the restarting effect, who takes the first turn of
 *   the new game (CR 728.1a)
 * @property exempt cards left in exile instead of joining their owners' decks (CR 728.5)
 * @property followUp the rest of the resolving ability's instructions, followed just before the new
 *   game's first untap step (CR 728.4); its pipeline names the [exempt] cards by their old ids
 * @property agendas what each player has chosen so far for the conspiracies they start the new game
 *   with, one entry per conspiracy in command-zone order. A player who hasn't been asked has no entry.
 */
@Serializable
data class GameRestartRequest(
    val startingPlayerId: EntityId,
    val exempt: List<EntityId> = emptyList(),
    val followUp: TurnStartFollowUp? = null,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val agendas: Map<EntityId, List<ConspiracyChoice>> = emptyMap(),
)

/**
 * [playerId] picks one of [options] for the conspiracy at [index] of the ones they start the
 * restarted game with. A [PrivateQuestion]: which conspiracy asks, and how many names it takes, is
 * hidden while it is face down (CR 702.106f).
 */
@Serializable
data class RestartAgendaContinuation(
    val playerId: EntityId,
    val index: Int,
    val options: List<String>,
) : AnswerContinuation, PrivateQuestion

/**
 * Parked beneath a restart's follow-up instructions when they stop to ask a question (an
 * "as this enters, choose …" of a card put onto the battlefield). Auto-resumed once they finish, it
 * starts the new game's first turn — the step the pre-game procedure would otherwise have taken.
 */
@Serializable
data object BeginFirstTurnContinuation : AutomaticContinuation

/**
 * Restarts the game (CR 728): the current game ends with no winner, loser or draw, and every player
 * still in it begins a new one following CR 103, with the restarting effect's controller as the
 * starting player (CR 728.1a).
 *
 * Every card the players own that is in the game — in any zone, phased out or not, cast or not —
 * becomes a card of its owner's new deck (CR 728.2), its printed self again. Tokens, copies of
 * cards, abilities on the stack and emblems are not cards and do not carry over, and nothing that
 * happened in the old game applies to the new one: life totals, counters, effects, designations and
 * turn history all start fresh. Cards outside the game (the sideboard) stay there, and an exempted
 * card stays in exile (CR 728.5). A commander goes back to its command zone (CR 103.2c) unless it
 * was exempted, and remains its deck's commander (CR 728.5a). An Attraction goes back to its owner's
 * Attraction deck instead, which is shuffled (CR 718.2), and the sticker sheets chosen for the game
 * stay available, with every sticker back on them. A player who already left the game is
 * not part of the new one.
 *
 * Every card in the new game is given a new entity id, minted in a shuffled order exactly as at
 * game setup, so an id the old game made public can't name a card in a new library or hand.
 *
 * The new game then begins: libraries are shuffled, each player draws seven, and the mulligan and
 * opening-hand procedure runs as at any game start. When it finishes, [GameRestartRequest.followUp]
 * runs (CR 728.4) — see [com.wingedsheep.engine.handlers.MulliganHandler.beginFirstTurn].
 */
class GameRestarter(
    private val cardRegistry: CardRegistry,
    /**
     * Starts the new game's first turn, following the restart's instructions first — for a game
     * set up without mulligans, which has no pre-game procedure to end in it (see
     * [com.wingedsheep.engine.handlers.MulliganHandler.beginFirstTurn]).
     */
    private val beginFirstTurn: ((GameState, List<GameEvent>) -> ExecutionResult)? = null,
) {
    private val newGame = NewGameProcedure(cardRegistry)

    fun restart(state: GameState, request: GameRestartRequest): ExecutionResult {
        val involved = state.turnOrder.filter { state.getEntity(it)?.has<PlayerLostComponent>() != true }
        askForAgenda(state, request, involved)?.let { return it }
        val starting = request.startingPlayerId.takeIf { it in involved } ?: involved.first()
        val exemptInExile = request.exempt.filter { state.logicalZone(it)?.zoneType == Zone.EXILE }.toSet()

        // Every seat stays in the turn order; a player who already left the game is not part of
        // the new one, but keeps their seat.
        var fresh = newGame.emptyGame(state, newGame.turnOrderFrom(state, state.turnOrder.toSet(), starting))
            // A restarted subgame is still a subgame of the same main game, which is unaffected (CR 728.6).
            .copy(mainGame = state.mainGame)

        // The cards each involved player owns, with the zone each starts the new game in.
        val cardsByOwner = newGame.cardsInGame(state, involved.toSet())
            .filterNot { it.container.has<ConspiracyComponent>() }
            .groupBy { it.owner }
        val idMap = mutableMapOf<EntityId, EntityId>()
        val attractions = involved.associateWith { state.attractionDecks[it].orEmpty() }.toMutableMap()
        for ((owner, cards) in cardsByOwner) {
            val placed = cards.mapNotNull { card ->
                if (card.id !in exemptInExile) newGame.attractionEntry(card)?.let {
                    attractions[owner] = attractions.getValue(owner) + it
                    return@mapNotNull null
                }
                val zone = when {
                    card.id in exemptInExile -> Zone.EXILE
                    card.container.has<CommanderComponent>() -> Zone.COMMAND
                    else -> Zone.LIBRARY
                }
                Triple(card.id, newGame.printedCard(card.container, owner), zone)
            }
            val (next, ids) = newGame.placeUnderFreshIds(fresh, owner, placed)
            fresh = next
            idMap += ids
        }

        fresh = newGame.shuffleAttractionDecks(fresh, attractions)
            .copy(stickerSheets = state.stickerSheets.filterKeys { it in involved })

        for (playerId in state.turnOrder) {
            val old = state.getEntity(playerId) ?: continue
            fresh = fresh.withEntity(
                playerId,
                if (playerId in involved) newGame.newPlayer(old, playerId == starting, idMap) else old
            )
        }
        // CR 315.3, 728.2: a conspiracy participates in the new game but can never be
        // shuffled into a deck. It is a fresh command-zone object, with the names and numbers its
        // owner chose for the new game ([askForAgenda]).
        // Cards previously exiled have become cards of the new game, not new pregame exiles.
        for (owner in involved) {
            val agendas = conspiraciesIn(state, owner)
            val notes = state.getEntity(owner)?.get<DraftNotesComponent>()
            if (agendas.isEmpty() && notes == null) continue
            val setup = DraftSetup(
                conspiracies = choicesFor(state, request, owner),
                entirePool = agendas.any { it.rules.needsEntirePool && it.poolConditionMet },
                notes = notes?.notes ?: DraftNotes()
            )
            fresh = fresh.prepareDraft(owner, setup, cardRegistry)
        }
        // Cards outside the game (CR 100.4) aren't involved in it and stay where they are, as they are.
        for ((key, ids) in state.zones) {
            if (key.zoneType != Zone.SIDEBOARD || key.ownerId !in involved) continue
            for (id in ids) {
                val container = state.getEntity(id) ?: continue
                fresh = fresh.withEntity(id, container).addToZone(key, id)
            }
        }
        // Vanguard avatars aren't cards of a deck; they keep their place in the command zone.
        for ((key, ids) in state.zones) {
            if (key.zoneType != Zone.COMMAND) continue
            for (avatarId in ids) {
                val container = state.getEntity(avatarId) ?: continue
                val owner = container.get<VanguardAvatarComponent>()?.ownerId ?: continue
                if (owner !in involved) continue
                fresh = fresh.withEntity(avatarId, container).addToZone(ZoneKey(owner, Zone.COMMAND), avatarId)
            }
        }

        val (dealt, dealEvents) = newGame.dealOpeningHands(fresh, involved)
        fresh = dealt
        val events = listOf<GameEvent>(GameRestartedEvent(starting)) + dealEvents

        fresh = fresh.copy(restartFollowUp = request.followUp?.let { remap(it, idMap) })
        if (newGame.mulligansSkipped(fresh, involved) && beginFirstTurn != null) return beginFirstTurn.invoke(fresh, events)
        return ExecutionResult.success(fresh, events)
    }

    private fun conspiraciesIn(state: GameState, owner: EntityId): List<ConspiracyComponent> =
        state.getZone(owner, Zone.COMMAND).mapNotNull { state.getEntity(it)?.get<ConspiracyComponent>() }

    /** What [owner] has chosen for their conspiracies so far; nothing yet for one that needs no choice. */
    private fun choicesFor(state: GameState, request: GameRestartRequest, owner: EntityId): List<ConspiracyChoice> =
        request.agendas[owner] ?: conspiraciesIn(state, owner).map { ConspiracyChoice(it.choice.card) }

    /**
     * Asks for the next name or number of a conspiracy, or returns null once all are chosen. The new
     * game follows the setup procedure (CR 728.1), so names are chosen anew as the conspiracies are
     * put into the command zone (CR 702.106a), each player's in turn order. The finished game is
     * still in place meanwhile: nothing of the new one exists until every choice is made.
     */
    private fun askForAgenda(state: GameState, request: GameRestartRequest, involved: List<EntityId>): ExecutionResult? {
        if (!state.anyEntityHas<ConspiracyComponent>()) return null
        val start = involved.indexOf(request.startingPlayerId).coerceAtLeast(0)
        for (player in involved.drop(start) + involved.take(start)) {
            val rules = conspiraciesIn(state, player).map { it.rules }
            for ((index, choice) in choicesFor(state, request, player).withIndex()) {
                val names = choice.names.size < rules[index].hiddenNames
                if (!names && (choice.number != null || rules[index].numberChoices.isEmpty())) continue
                val options = if (names) cardRegistry.cardNamesIn(CardNamePool.ANY).minus(choice.names.toSet()).sorted()
                    else rules[index].numberChoices.map { it.toString() }
                val what = if (!names) "Choose a number" else if (choice.names.isEmpty()) "Name a card" else "Name a different card"
                return state.suspendForDecision(
                    question = { id -> ChooseOptionDecision(
                        id = id, playerId = player,
                        prompt = "The game is restarting. $what for ${choice.card}",
                        context = DecisionContext(sourceName = choice.card, phase = DecisionPhase.RESOLUTION, sourceIsPrivate = true),
                        options = options,
                    ) },
                    answer = RestartAgendaContinuation(player, index, options),
                )
            }
        }
        return null
    }

    /** [state] with [chosen] recorded for the choice [answered] asked for. The settle boundary asks on. */
    fun withAgenda(state: GameState, answered: RestartAgendaContinuation, chosen: String): GameState {
        val request = state.pendingRestart ?: return state
        val rules = conspiraciesIn(state, answered.playerId)[answered.index].rules
        val choices = choicesFor(state, request, answered.playerId).mapIndexed { index, choice ->
            when {
                index != answered.index -> choice
                choice.names.size < rules.hiddenNames -> choice.copy(names = choice.names + chosen)
                else -> choice.copy(number = chosen.toInt())
            }
        }
        return state.copy(pendingRestart = request.copy(agendas = request.agendas + (answered.playerId to choices)))
    }

    private fun remap(followUp: TurnStartFollowUp, idMap: Map<EntityId, EntityId>): TurnStartFollowUp {
        val context = followUp.context
        return followUp.copy(context = context.copy(
            sourceId = context.sourceId?.let { idMap[it] },
            pipeline = PipelineState(
                storedCollections = context.pipeline.storedCollections.mapValues { (_, ids) -> ids.mapNotNull { idMap[it] } }
            ),
        ))
    }
}
