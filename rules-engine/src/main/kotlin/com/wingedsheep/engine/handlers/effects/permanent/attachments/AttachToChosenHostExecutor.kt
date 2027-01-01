package com.wingedsheep.engine.handlers.effects.permanent.attachments

import com.wingedsheep.engine.core.AttachToChosenHostContinuation
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.TargetRequirementInfo
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.AttachToChosenHostEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for [AttachToChosenHostEffect] — "attach target Aura attached to a creature to another
 * creature" (Autumn-Tail, Kitsune Sage).
 *
 * The new host is chosen at resolution, not targeted, so hexproof and shroud don't limit it. The
 * candidates are the permanents matching the effect's host filter, minus the attachment's current
 * host ("another"), narrowed to those it could legally be attached to ([AttachmentMover.canAttach],
 * CR 701.3a). With none, nothing happens and the attachment stays put (CR 701.3b); otherwise the
 * controller picks one and [AttachToChosenHostContinuation] performs the move.
 *
 * With another `hostZone` the candidates are the cards in that zone of every player instead ("attach
 * this Aura to another instant card in a graveyard", Spellweaver Volute).
 *
 * With `from` set, every attachment in that pipeline collection moves onto the one chosen host
 * (Glamer Spinners): only hosts all of them could be attached to, and none is on already, are
 * offered — otherwise none move.
 */
class AttachToChosenHostExecutor(
    private val predicateEvaluator: PredicateEvaluator,
    private val cardRegistry: CardRegistry
) : EffectExecutor<AttachToChosenHostEffect> {

    override val effectType: KClass<AttachToChosenHostEffect> = AttachToChosenHostEffect::class

    override fun execute(
        state: GameState,
        effect: AttachToChosenHostEffect,
        context: EffectContext
    ): EffectResult {
        val attachments = if (effect.from != null) {
            context.pipeline.storedCollections[effect.from].orEmpty()
        } else {
            listOfNotNull(context.resolveTarget(effect.attachment, state))
        }.filter { it in state.getBattlefield() }.distinct()
        if (attachments.isEmpty()) return EffectResult.success(state)

        val currentHosts = attachments.mapNotNull { state.getEntity(it)?.get<AttachedToComponent>()?.targetId }.toSet()
        val projected = state.projectedState
        val predicateContext = PredicateContext.fromEffectContext(context)
        val players = effect.playerHosts
        val candidates = when {
            players != null -> context.resolvePlayerTargets(EffectTarget.PlayerRef(players), state)
            effect.hostZone == Zone.BATTLEFIELD -> state.getBattlefield()
            else -> state.turnOrder.flatMap { state.getZone(it, effect.hostZone) }
        }
        val legalHosts = candidates.filter { hostId ->
            (effect.allowCurrentHost || hostId !in currentHosts) &&
                (players != null || predicateEvaluator.matches(state, projected, hostId, effect.hostFilter, predicateContext)) &&
                attachments.all { AttachmentMover.canAttach(state, predicateEvaluator, cardRegistry, it, hostId) }
        }
        if (legalHosts.isEmpty()) return EffectResult.success(state)
        if (effect.random) {
            val draw = com.wingedsheep.engine.handlers.effects.RandomTargetDraw.draw(state, context.controllerId, context.sourceId, legalHosts)
            val host = draw.chosenId
            var current = draw.state
            val events = mutableListOf<com.wingedsheep.engine.core.GameEvent>(draw.event)
            for (attachment in attachments) {
                val (moved, changes) = AttachmentMover.attach(current, attachment, host, context.controllerId)
                current = moved
                events += changes
            }
            return EffectResult.success(current, events)
        }

        val prompt = attachments.singleOrNull()
            ?.let { "Choose what ${state.getEntity(it)?.get<CardComponent>()?.name ?: "it"} attaches to" }
            ?: "Choose the permanent all ${attachments.size} attachments move to"
        val decision = { decisionId: String -> ChooseTargetsDecision(
            id = decisionId,
            playerId = context.controllerId,
            prompt = prompt,
            context = DecisionContext(
                sourceId = context.sourceId,
                sourceName = context.sourceId?.let { state.getEntity(it)?.get<CardComponent>()?.name },
                phase = DecisionPhase.RESOLUTION
            ),
            targetRequirements = listOf(
                TargetRequirementInfo(
                    index = 0,
                    description = if (effect.allowCurrentHost) effect.hostDescription
                        else if (attachments.size == 1) "another ${effect.hostDescription}"
                        else "the permanent all ${attachments.size} attachments move to",
                    minTargets = 1,
                    maxTargets = 1
                )
            ),
            legalTargets = mapOf(0 to legalHosts)
        ) }
        val continuation = AttachToChosenHostContinuation(
            attachmentIds = attachments,
            controllerId = context.controllerId
        )
        return EffectResult.from(state.suspendForDecision(decision, continuation, emptyList()))
    }
}
