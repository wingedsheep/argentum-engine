package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.TargetFinder
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.TargetOpponent
import com.wingedsheep.sdk.scripting.targets.TargetOpponentOrPlaneswalker
import com.wingedsheep.sdk.scripting.targets.TargetPlayer
import com.wingedsheep.sdk.scripting.targets.TargetRequirement

/**
 * Evaluates the optional [com.wingedsheep.sdk.scripting.targets.TargetPlayer.restriction] /
 * [com.wingedsheep.sdk.scripting.targets.TargetOpponent.restriction] against a single candidate
 * player (CR 115). The candidate is bound to [Player.Candidate] via
 * [EffectContext.candidatePlayerId] so the restriction can read its life total, turn trackers,
 * controlled permanents, etc. through the normal [Condition] vocabulary.
 *
 * This is the *single* place the restriction is interpreted: legal-target enumeration in
 * `TargetFinder`, legal-action enumeration in `TargetEnumerationUtils`, validation in
 * `TargetValidator`, the CR 608.2b re-check in `ResolutionTargetValidator`, and an Aura's "enchant
 * player" / "enchant opponent" in `EnchantRestriction` all ask [admits], so they can never diverge.
 */
object PlayerTargetRestriction {

    /**
     * True if [requirement] describes [candidatePlayerId]: a player still in the game, an opponent of [controllerId] where it says
     * "opponent" (CR 102.3 — never a teammate), who satisfies its restriction. Says nothing about
     * hexproof, shroud or protection, which are not part of the requirement. [alreadyChosen] asks it
     * of a target chosen earlier, which skips a restriction that only limits the choice
     * ([TargetOpponent.restrictionOnlyWhenChosen]).
     */
    fun admits(
        state: GameState,
        requirement: TargetRequirement?,
        candidatePlayerId: EntityId,
        controllerId: EntityId,
        sourceId: EntityId? = null,
        triggeringEntityId: EntityId? = null,
        triggeringPlayerId: EntityId? = null,
        alreadyChosen: Boolean = false,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        if (candidatePlayerId !in state.activePlayers) return false
        if ((requirement is TargetOpponent || requirement is TargetOpponentOrPlaneswalker) &&
            !state.isOpponentOf(candidatePlayerId, controllerId)) return false
        val restriction = when (requirement) {
            is TargetPlayer -> requirement.restriction
            is TargetOpponent -> requirement.restriction.takeUnless { alreadyChosen && requirement.restrictionOnlyWhenChosen }
            else -> null
        }
        return isSatisfied(state, restriction, candidatePlayerId, controllerId, sourceId,
            triggeringEntityId, triggeringPlayerId, predicateEvaluator)
    }

    /**
     * True if [candidatePlayerId] satisfies [restriction] (or there is no restriction).
     *
     * @param controllerId the player choosing the target — used to resolve `Player.You`/`Opponent`
     *   inside the restriction, so "an opponent who ..." reads relative to the chooser.
     * @param sourceId the targeting source, for source-relative restriction reads.
     * @param triggeringEntityId / [triggeringPlayerId] the trigger's bound entity and player, when a
     *   triggered ability is choosing — so a restriction can read [Player.TriggeringPlayer]
     *   ("choose another target player" than the one who cast the spell, The Lord of Pain).
     */
    private fun isSatisfied(
        state: GameState,
        restriction: Condition?,
        candidatePlayerId: EntityId,
        controllerId: EntityId,
        sourceId: EntityId? = null,
        triggeringEntityId: EntityId? = null,
        triggeringPlayerId: EntityId? = null,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        if (restriction == null) return true
        val context = EffectContext(
            sourceId = sourceId,
            controllerId = controllerId,
            candidatePlayerId = candidatePlayerId,
            triggeringEntityId = triggeringEntityId,
            triggeringPlayerId = triggeringPlayerId
        )
        return predicateEvaluator.conditions.evaluate(state, restriction, context)
    }
}
