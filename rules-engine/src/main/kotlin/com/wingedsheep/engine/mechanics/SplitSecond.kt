package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.state.components.identity.withTextChangesOf
import com.wingedsheep.engine.state.components.stack.isFaceDownObject
import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.CrewVehicle
import com.wingedsheep.engine.core.CycleCard
import com.wingedsheep.engine.core.GameAction
import com.wingedsheep.engine.core.SaddleMount
import com.wingedsheep.engine.core.TypecycleCard
import com.wingedsheep.engine.handlers.ConditionEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.mechanics.mana.GrantedKeywordResolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.stack.SpellGrantedKeywordsComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.Scope

/**
 * Split second (CR 702.61) — the single read point for [Keyword.SPLIT_SECOND].
 *
 * "As long as this spell is on the stack, players can't cast other spells or activate abilities
 * that aren't mana abilities" (CR 702.61a). Mana abilities and special actions stay legal, and
 * triggered abilities trigger and are put on the stack as normal (CR 702.61b) — so the lock is a
 * restriction on *player actions*, not on the stack itself.
 *
 * Both halves of the offer/accept contract consult it:
 *  - [com.wingedsheep.engine.legalactions.LegalActionEnumerator] drops every locked offer, and
 *  - [com.wingedsheep.engine.core.ActionProcessor.validate] (plus `ActivationValidator` for
 *    [ActivateAbility], which alone knows whether the ability is a mana ability) rejects one.
 *
 * A spell has split second when it prints the keyword, when a one-shot grant stamped it onto that
 * spell ([SpellGrantedKeywordsComponent]), or when a permanent its controller controls grants it
 * through `GrantKeywordToOwnSpells` (Samut, Tyrant of Naktamun), or while the condition on its own
 * "if this spell was kicked, it has split second" holds (Molten Disaster — a
 * [ConditionalStaticAbility] over a self-scoped [GrantKeyword]). A face-down spell has no printed
 * abilities (CR 708.2), but can receive an external grant. Only spells count — an ability on the stack can't have
 * split second.
 */
object SplitSecond {

    const val REJECTION =
        "A spell with split second is on the stack — only mana abilities and special actions are allowed"

    /** True while at least one spell with split second is on the stack. */
    fun isLocked(state: GameState, cardRegistry: CardRegistry, conditions: ConditionEvaluator): Boolean {
        if (state.stack.isEmpty()) return false
        return state.stack.any { hasSplitSecond(state, cardRegistry, conditions, it) }
    }

    /**
     * Would the lock forbid [action]? Casting any spell and activating any non-mana ability —
     * cycling, typecycling, crew and saddle are activated abilities with their own action shapes.
     * [ActivateAbility] is answered by [isManaAbility], since only the ability lookup knows.
     * Everything else (special actions, decisions, passing, combat declarations) is untouched.
     */
    fun forbids(action: GameAction, isManaAbility: Boolean = false): Boolean = when (action) {
        is CastSpell, is CycleCard, is TypecycleCard, is CrewVehicle, is SaddleMount -> true
        is ActivateAbility -> !isManaAbility && action.abilityId != ActivateAbility.DISCARD_FROM_HAND
        else -> false
    }

    private fun hasSplitSecond(
        state: GameState,
        cardRegistry: CardRegistry,
        conditions: ConditionEvaluator,
        stackObjectId: EntityId
    ): Boolean {
        val container = state.getEntity(stackObjectId) ?: return false
        val spell = container.get<SpellOnStackComponent>() ?: return false
        val controllerId = container.get<ControllerComponent>()?.playerId ?: spell.casterId
        if (container.isFaceDownObject) {
            return GrantedKeywordResolver(cardRegistry).hasKeyword(
                state, controllerId, FaceDownSpell.definition, Keyword.SPLIT_SECOND, stackObjectId,
            )
        }
        if (container.get<SpellGrantedKeywordsComponent>()?.keywords?.contains(Keyword.SPLIT_SECOND.name) == true) {
            return true
        }
        val cardDef = container.get<CardComponent>()
            ?.let { cardRegistry.getCard(it.cardDefinitionId) } ?: return false
        if (ownConditionGivesSplitSecond(state, cardDef, conditions, stackObjectId, spell)) return true
        return GrantedKeywordResolver(cardRegistry).hasKeyword(state, controllerId, cardDef, Keyword.SPLIT_SECOND, stackObjectId)
    }

    /**
     * The spell's own "if …, it has split second", judged against the spell as it sits on the stack
     * with its cast-time choices locked in — so a copy of a kicked spell, which copies that choice
     * (CR 707.10), has it too.
     */
    private fun ownConditionGivesSplitSecond(
        state: GameState,
        cardDef: CardDefinition,
        conditions: ConditionEvaluator,
        spellId: EntityId,
        spell: SpellOnStackComponent,
    ): Boolean = cardDef.script.staticAbilities.withTextChangesOf(state, spellId).any { ability ->
        val grant = (ability as? ConditionalStaticAbility)?.ability as? GrantKeyword
        grant != null && grant.keyword == Keyword.SPLIT_SECOND.name && grant.filter.scope == Scope.Self &&
            conditions.evaluate(state, ability.condition, EffectContext.forSpellOnStack(spellId, spell))
    }
}
