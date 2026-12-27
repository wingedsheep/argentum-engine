package com.wingedsheep.engine.mechanics.variants

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.event.PendingTrigger
import com.wingedsheep.engine.event.PlayerActionPermission
import com.wingedsheep.engine.event.TriggerContext
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.VariantDecks
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.EnteredThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.TimestampComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.VariantEventKind as Kind
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.GrantPlayerActionEffect
import com.wingedsheep.sdk.scripting.effects.PlayerActionTiming
import com.wingedsheep.sdk.scripting.effects.VariantDeckEffect
import com.wingedsheep.sdk.scripting.effects.VariantDeckEffect.Operation

/** The single planar deck option and the starting player's scheme deck. */
internal object VariantDeckService {
    fun setup(state: GameState, cards: CardRegistry, planes: List<String>, schemes: List<String>): GameState {
        val types = planes.map { cards.requireCard(it).typeLine.cardTypes }
        require(types.all { CardType.PLANE in it || CardType.PHENOMENON in it })
        require(planes.isEmpty() || types.any { CardType.PLANE in it })
        require(schemes.all { CardType.SCHEME in cards.requireCard(it).typeLine.cardTypes })
        val (planar, shuffled) = state.nextRandom { shuffle(planes) }
        val (scheme, ready) = shuffled.nextRandom { shuffle(schemes) }
        // CR 901.15a limits a communal deck to two phenomena per player. Randomize which
        // ones participate when a product supplies more than fit at this table.
        var phenomena = 0
        val selected = planar.filter {
            CardType.PHENOMENON !in cards.requireCard(it).typeLine.cardTypes || ++phenomena <= 2 * state.turnOrder.size
        }
        return ready.copy(variants = VariantDecks(
            planarDeck = selected, schemeDeck = scheme, archenemy = ready.activePlayerId.takeIf { schemes.isNotEmpty() }
        ))
    }

    fun beginTurn(state: GameState, zones: ZoneTransitionService): GameState {
        val decks = state.variants ?: return state
        val player = state.activePlayerId ?: return state
        if (decks.planarDeck.isEmpty() && decks.planes.isEmpty()) return state
        var current = state.copy(variants = decks.copy(
            rolls = 0, replaceRollWalkUntil = decks.replaceRollWalkUntil?.takeUnless { it == player }
        ))
        if (decks.planes.isEmpty()) {
            // The starting plane is turned face up without triggering any abilities (CR 901.5).
            current = walk(current, zones, onlyPlanes = true).state
        } else {
            for (id in decks.planes) {
                val owner = current.getEntity(id)?.get<OwnerComponent>()?.playerId ?: continue
                if (owner != player) {
                    // Same object, new planar controller. Preserve counters and linked objects.
                    val from = ZoneKey(owner, Zone.COMMAND)
                    val to = ZoneKey(player, Zone.COMMAND)
                    current = current.moveToZone(id, from, to).updateEntity(id) {
                        it.with(OwnerComponent(player)).with(ControllerComponent(player))
                            .with(it.get<CardComponent>()!!.copy(ownerId = player))
                    }
                }
                current = current.updateEntity(id) { it.without<EnteredThisTurnComponent>() }
            }
        }
        return grantRoll(current)
    }

    private fun grantRoll(state: GameState): GameState {
        val decks = state.variants ?: return state
        val player = state.activePlayerId ?: return state
        val mana = ManaCost.ZERO.increaseGeneric(decks.rolls)
        val (id, allocated) = state.newRoutingId()
        val permission = PlayerActionPermission(
            id, player, GrantPlayerActionEffect(
                cost = PayCost.Atom(CostAtom.Mana(mana)), effect = VariantDeckEffect(Operation.ROLL),
                // This is an inherent permission. It is replaced on each roll and each change of
                // active player, independently of spells whose grants expire at cleanup.
                duration = Duration.Permanent,
                timing = PlayerActionTiming.Sorcery, actionDescription = "Roll the planar die ({${decks.rolls}})"
            ), EffectContext(null, player), emptyMap()
        )
        return allocated.copy(playerActionPermissions = state.playerActionPermissions.filterNot {
            (it.action.effect as? VariantDeckEffect)?.operation == Operation.ROLL
        } + permission)
    }

    fun roll(state: GameState, player: EntityId): EffectResult {
        val decks = state.variants ?: return EffectResult.success(state)
        val (roll, drawn) = state.nextRandom { nextInt(6) }
        val next = grantRoll(drawn.copy(variants = decks.copy(rolls = decks.rolls + 1)))
        val events = mutableListOf<GameEvent>()
        events += VariantDeckEvent(player, Kind.ROLL)
        when {
            roll == 0 -> events += VariantDeckEvent(player, Kind.PLANESWALK_SYMBOL)
            roll == 1 || decks.blanksAreChaos -> events += chaos(next).events
            else -> events += VariantDeckEvent(player, Kind.BLANK)
        }
        return EffectResult.success(next, events)
    }

    fun chaos(state: GameState): EffectResult {
        val player = state.activePlayerId ?: return EffectResult.success(state)
        return EffectResult.success(state, state.variants?.planes.orEmpty().map {
            VariantDeckEvent(player, Kind.CHAOS, it, state.getEntity(it)?.get<CardComponent>()?.name)
        })
    }

    private fun reveal(state: GameState, zones: ZoneTransitionService, name: String, player: EntityId): Pair<EntityId, GameState> {
        val card = zones.cardRegistry.requireCard(name)
        val (id, allocated) = state.newEntity()
        var entity = CardEntityFactory.create(card, player).with(TimestampComponent(state.timestamp + 1))
            .with(EnteredThisTurnComponent)
        val handler = StaticAbilityHandler(zones.cardRegistry)
        entity = handler.addContinuousEffectComponent(entity, card)
        entity = handler.addReplacementEffectComponent(entity, card)
        return id to allocated.copy(timestamp = state.timestamp + 1).withEntity(id, entity)
            .addToZone(ZoneKey(player, Zone.COMMAND), id)
    }

    fun walk(
        state: GameState, zones: ZoneTransitionService, count: Int = 1, keep: Boolean = false,
        onlyPlanes: Boolean = false, chaosOnly: Boolean = false
    ): EffectResult {
        var decks = state.variants ?: return EffectResult.success(state)
        val player = state.activePlayerId ?: return EffectResult.success(state)
        val events = mutableListOf<GameEvent>()
        var current = state
        val returned = mutableListOf<String>()
        if (!keep) {
            for (id in decks.planes) {
                val card = current.getEntity(id)?.get<CardComponent>() ?: continue
                if (CardType.PLANE in card.typeLine.cardTypes) {
                    events += VariantDeckEvent(player, Kind.DEPART, id, card.name)
                    decks = decks.copy(blanksAreChaos = false)
                }
                current = current.removeEntity(id)
                returned += card.name
            }
            val (phased, phaseEvents) = zones.phaseInHeldBy(current, decks.planes)
            current = phased
            events += phaseEvents
            decks = decks.copy(planes = emptyList())
        }
        val choices = decks.planarDeck.toMutableList()
        val skipped = mutableListOf<String>()
        var found = 0
        while (found < count && choices.isNotEmpty()) {
            val name = choices.removeAt(0)
            val plane = CardType.PLANE in zones.cardRegistry.requireCard(name).typeLine.cardTypes
            if (onlyPlanes && !plane) {
                skipped += name
                continue
            }
            found++
            if (chaosOnly) {
                skipped += name
                events += VariantDeckEvent(player, Kind.CHAOS, cardName = name)
                break
            }
            val (id, visible) = reveal(current, zones, name, player)
            current = visible
            decks = decks.copy(planes = decks.planes + id)
            events += VariantDeckEvent(player, if (plane) Kind.ARRIVE else Kind.ENCOUNTER, id, name)
        }
        val (bottom, shuffled) = current.nextRandom { shuffle(returned) }
        val next = decks.copy(planarDeck = choices + bottom + skipped)
        return EffectResult.success(shuffled.copy(variants = next), events)
    }

    fun setInMotion(state: GameState, zones: ZoneTransitionService, repeatId: EntityId? = null): EffectResult {
        var decks = state.variants ?: return EffectResult.success(state)
        val player = decks.archenemy ?: return EffectResult.success(state)
        var current = state
        val events = mutableListOf<GameEvent>()
        val count = if (decks.tripleNextScheme) 3 else 1
        decks = decks.copy(tripleNextScheme = false)
        repeat(count) { index ->
            val id = if (repeatId != null && index == 0) {
                if (repeatId !in decks.schemes) return@repeat
                repeatId
            } else {
                val name = decks.schemeDeck.firstOrNull() ?: return@repeat
                val (fresh, visible) = reveal(current, zones, name, player)
                current = visible
                decks = decks.copy(schemeDeck = decks.schemeDeck.drop(1), schemes = decks.schemes + fresh)
                fresh
            }
            val card = current.getEntity(id)?.get<CardComponent>() ?: return@repeat
            events += VariantDeckEvent(player, Kind.MOTION, id, card.name)
            if (Supertype.ONGOING !in card.typeLine.supertypes) {
                events += VariantDeckEvent(player, Kind.NON_ONGOING_MOTION, id, card.name, faceUpSchemes = decks.schemes)
            }
        }
        return EffectResult.success(current.copy(variants = decks), events)
    }

    fun abandon(state: GameState, id: EntityId): EffectResult = returnScheme(state, id, Kind.ABANDON)

    fun complete(state: GameState, id: EntityId): EffectResult = returnScheme(state, id, Kind.COMPLETE)

    private fun returnScheme(state: GameState, id: EntityId, kind: Kind): EffectResult {
        val decks = state.variants ?: return EffectResult.success(state)
        if (id !in decks.schemes) return EffectResult.success(state)
        val card = state.getEntity(id)?.get<CardComponent>() ?: return EffectResult.success(state)
        // Both go to the bottom, but only ongoing schemes are abandoned (CR 701.33a).
        if ((Supertype.ONGOING in card.typeLine.supertypes) != (kind == Kind.ABANDON)) return EffectResult.success(state)
        return EffectResult.success(state.removeEntity(id).copy(variants = decks.copy(
            schemes = decks.schemes - id, schemeDeck = decks.schemeDeck + card.name
        )), listOf(VariantDeckEvent(requireNotNull(decks.archenemy), kind, id, card.name)))
    }

    private val rollTrigger = TriggeredAbility(
        id = AbilityId("inherent_planar_die_planeswalk"),
        trigger = EventPattern.Variant(Kind.PLANESWALK_SYMBOL),
        binding = TriggerBinding.ANY,
        effect = VariantEffects.planeswalk(),
        descriptionOverride = "Whenever you roll the Planeswalker symbol, planeswalk."
    )

    /** Inherent trigger and last-known abilities with no face-up source at detection time. */
    fun detectDetached(events: List<GameEvent>, triggers: MutableList<PendingTrigger>, registry: CardRegistry) {
        for (event in events.filterIsInstance<VariantDeckEvent>()) {
            val abilities = when {
                event.kind == Kind.PLANESWALK_SYMBOL -> listOf(rollTrigger)
                event.kind == Kind.DEPART || (event.kind == Kind.CHAOS && event.cardId == null) ->
                    registry.requireCard(requireNotNull(event.cardName)).script.triggeredAbilities.filter {
                        it.trigger == EventPattern.Variant(event.kind)
                    }
                else -> continue
            }
            for (ability in abilities) triggers += PendingTrigger(
                ability = ability, sourceId = event.cardId ?: event.playerId,
                sourceName = event.cardName ?: "Planar die", controllerId = event.playerId,
                triggerContext = TriggerContext.fromEvent(event)
            )
        }
    }
}
