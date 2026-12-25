package com.wingedsheep.engine.handlers.actions

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.OpponentChosenTargetsContinuation
import com.wingedsheep.engine.core.OpponentTargetAnnouncement
import com.wingedsheep.engine.core.OpponentTargetChooserContinuation
import com.wingedsheep.engine.core.TargetRequirementInfo
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.TargetingSourceType
import com.wingedsheep.engine.mechanics.targeting.ControllingOpponentTargets
import com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality
import com.wingedsheep.engine.mechanics.targeting.withTargetConstraints
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetRequirement

/**
 * The "… of an opponent's choice" step of announcing a spell or activated ability: ask an opponent
 * for the targets that are theirs to pick, and merge the answer with the announcing player's own.
 *
 * Targets are chosen before costs are paid (CR 601.2c, 602.2b), so both handlers ask before any
 * cost work. Legality is judged for the announcing player, whose targets these are: an opponent
 * can't pick a creature of theirs with hexproof.
 */
internal class OpponentChosenTargets(private val targetFinder: TargetFinder) {

    /**
     * Ask for the opponent-chosen targets among [requirements], or null when there are none. With
     * several opponents who could choose, [action]'s player first picks which one does.
     */
    fun ask(
        state: GameState,
        action: GameAction,
        sourceName: String,
        requirements: List<TargetRequirement>,
    ): ExecutionResult? {
        val theirs = requirements.filter(ControllingOpponentTargets::isOpponentChosen)
        if (theirs.isEmpty()) return null
        // [merge] deals the picks back out by consuming exactly `count` targets per requirement (the
        // positional model EffectContext.buildNamedTargets uses on resolution). A variable count
        // would misalign them, so refuse that shape before bothering an opponent with it.
        if (requirements.any { it.minCount != it.count || it.optional || it.unlimited }) {
            return ExecutionResult.error(state, "Opponent-chosen targets are only supported with fixed-count requirements")
        }
        return askNext(state, OpponentTargetAnnouncement(action, sourceName, requirements))
    }

    // Each occurrence of "of an opponent's choice" is independent (Volcanic Offering).
    fun askNext(state: GameState, announcement: OpponentTargetAnnouncement): ExecutionResult {
        val action = announcement.action
        val theirs = announcement.requirements.filter(ControllingOpponentTargets::isOpponentChosen)
        val req = theirs[announcement.previousChoices.size]
        val target = if (theirs.size == 1) "a target" else req.description.removeSuffix(" of an opponent's choice")
        if (req.chooser == TargetChooser.OpponentControllingFirstTarget) {
            val first = targetsOf(action).firstOrNull()
                ?: return ExecutionResult.error(state, "Choose the first target before its controller chooses")
            val decider = state.projectedState.getController(idOf(first))
                ?: return ExecutionResult.error(state, "The first target must have a controller")
            return askDecider(state, announcement, decider)
        }
        val opponentIds = ControllingOpponentTargets.deciders(
            state, req, state.getOpponents(action.playerId), legalTargets(state, announcement, req)
        )
        if (opponentIds.isEmpty()) return ExecutionResult.error(state, "No opponent available to choose a target")
        if (opponentIds.size == 1) return askDecider(state, announcement, opponentIds.single())
        return state.suspendForDecision(
            question = { decisionId ->
                ChooseOptionDecision(
                    id = decisionId,
                    playerId = action.playerId,
                    prompt = "Choose an opponent to choose $target for ${announcement.sourceName}",
                    context = context(announcement),
                    options = opponentIds.map { opponentId ->
                        state.getEntity(opponentId)?.get<PlayerComponent>()?.name ?: "Player ${opponentId.value}"
                    }
                )
            },
            answer = OpponentTargetChooserContinuation(announcement, opponentIds)
        )
    }

    /** Ask [deciderId] for the targets an opponent chooses. */
    fun askDecider(state: GameState, announcement: OpponentTargetAnnouncement, deciderId: EntityId): ExecutionResult {
        val action = announcement.action
        if (deciderId !in state.getOpponents(action.playerId)) {
            return ExecutionResult.error(state, "Chosen player is not an opponent")
        }
        val requirement = announcement.requirements.filter(ControllingOpponentTargets::isOpponentChosen)
            .get(announcement.previousChoices.size)
        val theirs = listOf(ControllingOpponentTargets.bind(requirement, deciderId))
        val legalTargets = mutableMapOf<Int, List<EntityId>>()
        val requirementInfos = theirs.mapIndexed { index, req ->
            val legal = NumericTargetEquality.eligible(state, legalTargets(state, announcement, req), req)
            if (legal.size < req.effectiveMinCount) {
                // The enumerators gate on this; guard the engine-direct path too.
                return ExecutionResult.error(state, "No legal target for opponent's choice")
            }
            legalTargets[index] = legal
            TargetRequirementInfo(
                index = index,
                description = ControllingOpponentTargets.describeTo(req, deciderId),
                mustDifferFromEarlier = req is TargetOther,
                minTargets = req.effectiveMinCount,
                maxTargets = if (req.unlimited) legal.size else req.count
            ).withTargetConstraints(state, req, legal)
        }
        // Shown to the opponent making the choice, so the "of an opponent's choice" the requirement
        // description carries is noise here.
        val prompt = "Choose ${theirs.joinToString(" and ") {
            ControllingOpponentTargets.describeTo(it, deciderId).removeSuffix(" of an opponent's choice")
        }} for ${announcement.sourceName}"
        return state.suspendForDecision(
            question = { decisionId ->
                ChooseTargetsDecision(
                    id = decisionId,
                    playerId = deciderId,
                    prompt = prompt,
                    context = context(announcement).copy(effectHint = controllerTargetsHint(state, action)),
                    targetRequirements = requirementInfos,
                    legalTargets = legalTargets
                )
            },
            answer = OpponentChosenTargetsContinuation(announcement, deciderId)
        )
    }

    private fun legalTargets(state: GameState, announcement: OpponentTargetAnnouncement, req: TargetRequirement): List<EntityId> {
        val action = announcement.action
        val sourceId = sourceOf(action)
        val xValue = (action as? CastSpell)?.xValue
        val legal = targetFinder.findLegalTargets(
            state, req, action.playerId, sourceId,
            targetingSourceType = if (action is CastSpell) TargetingSourceType.SPELL else TargetingSourceType.ACTIVATED_ABILITY,
            pipelineContext = xValue?.let { PredicateContext(controllerId = action.playerId, sourceId = sourceId, xValue = it) },
        )
        // "Another target": not one its controller already chose (CR 601.7b — they go first).
        return if (req is TargetOther) legal - (targetsOf(action) + announcement.previousChoices.flatten()).map(::idOf).toSet() else legal
    }

    /**
     * "Alice targets Hill Giant" — the controller chose first (CR 601.7b, 602.3b), and what they
     * chose is what the opponent's own pick turns on (which creature theirs will fight). Nothing
     * else shows it yet: the object isn't on the stack while its targets are being chosen.
     */
    private fun controllerTargetsHint(state: GameState, action: GameAction): String? {
        val names = targetsOf(action).mapNotNull { target ->
            val id = idOf(target)
            if (target is ChosenTarget.Player) state.getEntity(id)?.get<PlayerComponent>()?.name
            else state.getEntity(id)?.get<CardComponent>()?.name?.let { nameVisibleToAll(state, id, it) }
        }
        if (names.isEmpty()) return null
        val controller = state.getEntity(action.playerId)?.get<PlayerComponent>()?.name ?: return null
        return "$controller targets ${names.joinToString(" and ")}"
    }

    private fun context(announcement: OpponentTargetAnnouncement) = DecisionContext(
        sourceId = sourceOf(announcement.action),
        sourceName = announcement.sourceName,
        phase = DecisionPhase.CASTING
    )

    companion object {
        /**
         * The announcing player's targets and the opponent's [picks], in the script order of the
         * full requirement list, so each lands on the requirement it was chosen for.
         */
        fun merge(announcement: OpponentTargetAnnouncement, picks: List<ChosenTarget>): List<ChosenTarget> {
            val own = targetsOf(announcement.action).iterator()
            val theirs = picks.iterator()
            return announcement.requirements.flatMap { req ->
                val source = if (ControllingOpponentTargets.isOpponentChosen(req)) theirs else own
                List(req.count) { if (source.hasNext()) source.next() else null }.filterNotNull()
            }
        }

        private fun targetsOf(action: GameAction): List<ChosenTarget> = when (action) {
            is CastSpell -> action.targets
            is ActivateAbility -> action.targets
            else -> emptyList()
        }

        private fun idOf(target: ChosenTarget): EntityId = when (target) {
            is ChosenTarget.Player -> target.playerId
            is ChosenTarget.Permanent -> target.entityId
            is ChosenTarget.Spell -> target.spellEntityId
            is ChosenTarget.Card -> target.cardId
        }

        private fun sourceOf(action: GameAction): EntityId = when (action) {
            is CastSpell -> action.cardId
            is ActivateAbility -> action.sourceId
            else -> error("Only a spell or activated ability has targets an opponent chooses")
        }
    }
}
