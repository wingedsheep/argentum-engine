package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.sdk.scripting.targets.TargetRequirement

/**
 * "Target creature of an opponent's choice they control" ([TargetChooser.ControllingOpponent] —
 * Magus of the Arena, Preacher).
 *
 * "They" is nobody until the ability's controller has settled which opponent chooses, so the printed
 * requirement reads "an opponent controls" and [bind] pins it to that opponent as soon as they are
 * known. The bound requirement is what the question offers *and* what goes on the stack, so the
 * target is illegal once another player controls it (CR 608.2b), and an effect that changes the
 * target can only name another object the same opponent controls.
 */
internal object ControllingOpponentTargets {

    /** Whether an opponent, rather than the ability's controller, picks this requirement's target. */
    fun isOpponentChosen(requirement: TargetRequirement): Boolean =
        requirement.chooser == TargetChooser.Opponent || requirement.chooser == TargetChooser.ControllingOpponent ||
            requirement.chooser == TargetChooser.OpponentControllingFirstTarget

    /**
     * Which of [opponents] could make the choice (CR 602.3a): those controlling one of [legalTargets],
     * the legal targets of [requirement] before it is bound. Any opponent can make a choice that
     * isn't limited to their own permanents.
     */
    fun deciders(
        state: GameState,
        requirement: TargetRequirement,
        opponents: List<EntityId>,
        legalTargets: List<EntityId>,
    ): List<EntityId> {
        if (requirement.chooser != TargetChooser.ControllingOpponent) return opponents
        val controllers = legalTargets.mapNotNullTo(mutableSetOf()) { state.projectedState.getController(it) }
        return opponents.filter { it in controllers }
    }

    /**
     * Whether [legalTargets] leave nobody to choose for [requirement]: "an opponent controls" also
     * matches a teammate's permanents, and a teammate is no opponent (CR 102.3).
     */
    fun nobodyCanChoose(
        state: GameState,
        requirement: TargetRequirement,
        controllerId: EntityId,
        legalTargets: List<EntityId>,
    ): Boolean = requirement.chooser == TargetChooser.ControllingOpponent &&
        deciders(state, requirement, state.getOpponents(controllerId), legalTargets).isEmpty()

    /** [requirement] with "they" pinned to [deciderId]; any other requirement is returned as is. */
    fun bind(requirement: TargetRequirement, deciderId: EntityId): TargetRequirement =
        if (requirement.chooser != TargetChooser.ControllingOpponent) requirement
        else rescope(
            requirement,
            ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.SpecificEntity(deciderId))
        )

    /** The requirement's text as the player answering reads it: "target creature you control". */
    fun describeTo(requirement: TargetRequirement, chooserId: EntityId): String {
        val scope = (((requirement as? TargetOther)?.baseRequirement ?: requirement) as? TargetObject)
            ?.filter?.baseFilter?.controllerPredicate
        val mine = ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.SpecificEntity(chooserId))
        return if (scope == mine) rescope(requirement, ControllerPredicate.ControlledByYou).description
        else requirement.description
    }

    // The rescoped filter says whose permanents are legal, so what is left to say about the chooser
    // is that an opponent picks.
    private fun rescope(requirement: TargetRequirement, scope: ControllerPredicate): TargetRequirement =
        when (requirement) {
            is TargetObject -> requirement.copy(
                filter = requirement.filter.copy(
                    baseFilter = requirement.filter.baseFilter.copy(controllerPredicate = scope)
                ),
                chooser = TargetChooser.Opponent
            )
            is TargetOther -> requirement.copy(baseRequirement = rescope(requirement.baseRequirement, scope))
            else -> requirement
        }
}
