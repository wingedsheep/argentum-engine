package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.ai.engine.CombatMath
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PassPriority
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.legalactions.LegalAction
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * "Attack first, then tap it" — a vigilant creature's instant-speed "{T}: destroy target creature",
 * held through the steps before attackers are declared.
 *
 * Attacking doesn't tap a creature with vigilance (CR 702.20b), and tapping it once it attacks
 * neither removes it from combat nor stops its combat damage (CR 506.4b). So Possessed Nomad at
 * threshold can attack and still destroy the creature it would have destroyed before combat, while
 * the leaf, which prices only the destroyed creature, took the tap at once and gave up the attack.
 *
 * Held only where waiting gives up nothing:
 *
 *  - the source can attack every opponent untaxed, and everything that could block it together
 *    doesn't have the power (or the deathtouch) to kill it;
 *  - no other creature of ours could attack, so clearing a blocker first opens no other attack;
 *  - we have nothing else to spend the mana on first, so it is still there once we have attacked.
 *
 * Carried on [com.wingedsheep.ai.engine.AiProfile.vigilantTapRemovalAttacksFirst].
 */
internal object VigilantTapWindow {

    fun holds(
        state: GameState,
        playerId: EntityId,
        activation: ActivateAbility,
        intents: IntentCatalog,
        legalActions: ((GameState, EntityId) -> List<LegalAction>)?,
    ): Boolean {
        if (legalActions == null || !state.isActiveTurnFor(playerId) || state.stack.isNotEmpty()) return false
        if (state.step != Step.PRECOMBAT_MAIN && state.step != Step.BEGIN_COMBAT) return false
        val projected = state.projectedState
        val source = activation.sourceId
        if (!projected.hasKeyword(source, Keyword.VIGILANCE) || (projected.getPower(source) ?: 0) <= 0) return false
        if (CombatMath.getCreaturesThatCanAttack(state, projected, playerId) != listOf(source)) return false

        val ability = intents.activatedAbility(state, source, activation.abilityId) ?: return false
        if (ability.isManaAbility || ability.timing != TimingRule.InstantSpeed) return false
        if (!SelfTapGrowthWindow.tapsItself(ability.cost)) return false
        if (IntentTag.REMOVAL !in CardIntentAnalyzer.analyzeEffect(ability.effect, ability.targetRequirements).tags) return false

        val opponents = state.getOpponents(playerId)
        if (!intents.attacksUntaxed(state, source, opponents)) return false
        val blockers = opponents.flatMap { projected.getBattlefieldControlledBy(it) }.filter {
            projected.isCreature(it) && state.getEntity(it)?.has<TappedComponent>() != true
        }
        val toughness = (projected.getToughness(source) ?: 0) - (state.getEntity(source)?.get<DamageComponent>()?.amount ?: 0)
        if (blockers.any { projected.hasKeyword(it, Keyword.DEATHTOUCH) }) return false
        if (blockers.sumOf { (projected.getPower(it) ?: 0).coerceAtLeast(0) } >= toughness) return false

        return legalActions(state, playerId).none {
            val other = it.action
            it.affordable && !it.isManaAbility && other !is PassPriority && other !is PlayLand &&
                !(other is ActivateAbility && other.sourceId == source && other.abilityId == activation.abilityId)
        }
    }
}
