package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.CrewOrSaddleContributionEvent
import com.wingedsheep.engine.core.CrewOrSaddleKind
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.SaddleMount
import com.wingedsheep.engine.core.tap
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.mechanics.stack.StackResolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AbilityActivatedThisTurnComponent
import com.wingedsheep.engine.state.components.battlefield.CrewSaddleContributorsComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.CrewSaddleCost
import com.wingedsheep.sdk.scripting.effects.BecomeSaddledEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Handler for the [SaddleMount] action (CR 702.171a).
 *
 * Saddle is an activated ability whose cost is tapping any number of *other* untapped creatures
 * the player controls with total power >= the saddle requirement, and which can be activated only
 * as a sorcery. The cost (tapping creatures) is paid immediately; the effect (the permanent
 * becomes saddled until end of turn) goes on the stack as an activated ability.
 *
 * Mirrors [CrewVehicleHandler], but gated on sorcery-speed timing and resolving to a saddled
 * marker rather than animating the permanent into a creature.
 */
class SaddleMountHandler(
    private val cardRegistry: CardRegistry,
    private val stackResolver: StackResolver,
    private val castPermissionUtils: com.wingedsheep.engine.legalactions.utils.CastPermissionUtils? = null,
    private val manaSolver: com.wingedsheep.engine.mechanics.mana.ManaSolver? = null,
    private val costPaymentService: com.wingedsheep.engine.mechanics.cost.CostPaymentService? = null,
) : ActionHandler<SaddleMount> {
    override val actionType: KClass<SaddleMount> = SaddleMount::class

    override fun validate(state: GameState, action: SaddleMount): String? {
        if (!state.hasPriority(action.playerId)) {
            return "You don't have priority"
        }

        // "Activate only as a sorcery" (CR 702.171a)
        if (!state.step.isMainPhase || state.stack.isNotEmpty() ||
            !state.isActiveTurnFor(action.playerId)
        ) {
            return "Saddle can only be activated during your main phase while the stack is empty"
        }

        val mountContainer = state.getEntity(action.mountId)
            ?: return "Mount not found: ${action.mountId}"

        val mountCard = mountContainer.get<CardComponent>()
            ?: return "Not a card: ${action.mountId}"

        if (action.mountId !in state.getBattlefield()) {
            return "Mount is not on the battlefield"
        }

        val projected = state.projectedState
        if (projected.getController(action.mountId) != action.playerId) {
            return "You don't control this permanent"
        }

        // Saddle is an activated ability of the Mount (CR 702.171a), so a "players can't activate
        // abilities" static (Grand Abolisher) or a name lock (Pithing Needle) forbids it.
        if (castPermissionUtils?.isActivationForbidden(state, action.mountId, action.playerId) == true) {
            return "An effect prevents you from activating that ability right now"
        }

        val cardDef = cardRegistry.getCard(mountCard.cardDefinitionId)
            ?: return "Card definition not found"

        val saddleAbility = cardDef.keywordAbilities
            .filterIsInstance<KeywordAbility.Numeric>()
            .firstOrNull { it.keyword == Keyword.SADDLE }
            ?: return "This permanent doesn't have saddle"

        if (action.saddleCreatures.isEmpty()) {
            return "Must select at least one creature to saddle"
        }

        if (action.saddleCreatures.distinct().size != action.saddleCreatures.size) {
            return "Each creature can saddle only once"
        }

        var totalPower = 0
        for (creatureId in action.saddleCreatures) {
            if (creatureId == action.mountId) {
                return "A mount cannot saddle itself"
            }

            val creatureContainer = state.getEntity(creatureId)
                ?: return "Creature not found: $creatureId"

            if (creatureId !in state.getBattlefield()) {
                return "Creature is not on the battlefield: $creatureId"
            }

            if (projected.getController(creatureId) != action.playerId) {
                return "You don't control creature: $creatureId"
            }

            if (!projected.isCreature(creatureId)) {
                return "Not a creature: $creatureId"
            }

            if (creatureContainer.has<TappedComponent>()) {
                return "Creature is already tapped: $creatureId"
            }

            totalPower += CrewSaddleContributionEvaluator.evaluate(
                state = state,
                projected = projected,
                cardRegistry = cardRegistry,
                creatureId = creatureId,
                cost = CrewSaddleCost.SADDLE
            )
        }

        if (totalPower < saddleAbility.n) {
            return "Total power ($totalPower) is less than saddle requirement (${saddleAbility.n})"
        }

        // A cost-modifying static can add mana to the cost (Anointed Peacekeeper naming this card).
        val tax = TapForPowerActivationTax.of(castPermissionUtils, state, action.mountId, action.playerId)
        if (!TapForPowerActivationTax.canPay(manaSolver, state, action.playerId, tax, action.saddleCreatures)) {
            return "Not enough mana to pay the saddle cost ($tax)"
        }

        return null
    }

    override fun execute(state: GameState, action: SaddleMount): ExecutionResult {
        val mountContainer = state.getEntity(action.mountId)
            ?: return ExecutionResult.error(state, "Mount not found")

        val mountCard = mountContainer.get<CardComponent>()
            ?: return ExecutionResult.error(state, "Not a card")

        var currentState = state
        val events = mutableListOf<GameEvent>()

        // Pay the cost: tap each saddling creature (CR 702.171c — these creatures "saddle" it).
        for (creatureId in action.saddleCreatures) {
            val tapOutcome = tap(currentState, creatureId)
            currentState = tapOutcome.state
            events.addAll(tapOutcome.events)
            if (tapOutcome.tapped != null) {
                events.add(
                    CrewOrSaddleContributionEvent(
                        contributorId = creatureId,
                        permanentId = action.mountId,
                        controllerId = action.playerId,
                        kind = CrewOrSaddleKind.SADDLE
                    )
                )
            }
        }

        // Any tax is paid after the creatures are tapped, so none of them is also tapped for mana.
        val tax = TapForPowerActivationTax.of(castPermissionUtils, state, action.mountId, action.playerId)
        val (paidState, paidEvents) = TapForPowerActivationTax.pay(
            costPaymentService, currentState, state, action.playerId, action.mountId, tax
        ) ?: return TapForPowerActivationTax.unaffordable(state, "saddle")
        currentState = paidState
        events.addAll(paidEvents)

        // Record the saddlers so Mount payoffs can read "creatures that saddled it this turn".
        // Union across activations: saddle may be activated again even while already saddled.
        currentState = currentState.updateEntity(action.mountId) { c ->
            val existing = c.get<CrewSaddleContributorsComponent>()
            // Crew and saddle are activated abilities too — "was activated this turn".
            val activated = c.get<AbilityActivatedThisTurnComponent>() ?: AbilityActivatedThisTurnComponent()
            c.with(activated.withAnyActivated()).with(
                (existing ?: CrewSaddleContributorsComponent(creatureIds = emptySet())).let {
                    it.copy(creatureIds = it.creatureIds + action.saddleCreatures)
                }
            )
        }

        // ...and on the activator's per-turn memory of permanents whose abilities they activated
        // (saddling a Mount is an activated ability of that permanent, so it counts as "first" too).
        currentState = com.wingedsheep.engine.core.recordPermanentActivation(
            currentState, action.playerId, com.wingedsheep.engine.core.activationSourceSnapshot(state, action.mountId)
        )

        // Put the saddle ability on the stack: this permanent becomes saddled until end of turn.
        val abilityOnStack = ActivatedAbilityOnStackComponent(
            sourceId = action.mountId,
            objectReferences = com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(captured = true, origin = state.objectRef(action.mountId), source = state.objectRef(action.mountId)),
            sourceName = mountCard.name,
            controllerId = action.playerId,
            effect = BecomeSaddledEffect(target = EffectTarget.Self)
        )

        val stackResult = stackResolver.putActivatedAbility(currentState, abilityOnStack)
        currentState = stackResult.newState
        events.addAll(stackResult.events)

        // Detect and process triggers from tapping creatures.
        val allEvents = events.toList()
        return ExecutionResult.success(
            currentState.withPriority(action.playerId),
            allEvents
        )
    }

    companion object {
        fun create(services: EngineServices): SaddleMountHandler {
            return SaddleMountHandler(
                services.cardRegistry,
                services.stackResolver,
                services.castPermissionUtils,
                services.manaSolver,
                services.costPaymentService,
            )
        }
    }
}
