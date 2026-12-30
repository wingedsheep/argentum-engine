package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.handlers.actions.ability.extractManaCost
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.model.EntityId

/**
 * Build a [SpellPaymentContext] for an activated ability being paid for.
 *
 * Card-types and subtypes are the union of base ([CardComponent]) and projected values so
 * mana-spending restrictions that key on the source's type (e.g.
 * [com.wingedsheep.sdk.scripting.effects.ManaRestriction.CardTypeSpellsOrAbilitiesOnly],
 * [com.wingedsheep.sdk.scripting.effects.ManaRestriction.SubtypeSpellsOrAbilitiesOnly]) see
 * the correct types even when continuous effects (Mycosynth Lattice, Sea's Claim) modify
 * them. Works for any zone — projected types simply aren't reported for entities the layer
 * system doesn't project, which is why the base subtypes go through [paymentSubtypesOf] (so a
 * changeling source keeps every creature type outside the battlefield too).
 *
 * [ability] is the activated ability whose cost is being paid. It is a required parameter (nullable
 * rather than defaulted) so every activation site has to state what it is activating: facts about
 * the *ability* rather than its source — "is this an equip ability" (CR 702.6, for
 * [com.wingedsheep.sdk.scripting.effects.ManaRestriction.EquipAbilityActivationOnly]), "is this a Class
 * level-up" (CR 716.2c, for [com.wingedsheep.sdk.scripting.effects.ManaRestriction.ClassLevelUpOnly]) and "does its
 * cost contain {X} / {C}" (for [com.wingedsheep.sdk.scripting.effects.ManaRestriction.CostsContainingSymbolOnly])
 * — can't be recovered from [cardComponent]. Pass null only where the ability genuinely isn't resolvable
 * (a granted ability the caller can't look up); each fact then reads false, i.e. the
 * restriction refuses, which is the safe direction.
 */
internal fun buildAbilityPaymentContext(
    cardComponent: CardComponent,
    projected: ProjectedState,
    sourceId: EntityId,
    ability: com.wingedsheep.sdk.scripting.ActivatedAbility?,
    payerId: EntityId,
): SpellPaymentContext {
    // Built for every activated ability of every permanent on each enumeration, and the projection
    // nearly always agrees with the card, so the sets are only copied when it adds something.
    val printedTypes = cardComponent.typeLine.cardTypes
    val gainedTypes = projected.getTypes(sourceId)
        .mapNotNull { name -> CardType.entries.find { it.name == name }?.takeIf { it !in printedTypes } }
    val cardTypes = if (gainedTypes.isEmpty()) printedTypes else printedTypes + gainedTypes
    val printedSubtypes = paymentSubtypesOf(cardComponent)
    val projectedSubtypes = projected.getSubtypes(sourceId)
    val subtypes = if (printedSubtypes.containsAll(projectedSubtypes)) printedSubtypes else printedSubtypes + projectedSubtypes
    val manaCost = ability?.cost?.extractManaCost()
    // A grant can survive a change of control. Only its original beneficiary has the permission.
    val substitute = if (ability == null) null else projected.getBaseState().grantedActivatedAbilities
        .firstOrNull { it.entityId == sourceId && it.ability.id == ability.id && it.controllerId == payerId }
        ?.substituteColor
    return SpellPaymentContext(
        substituteColor = substitute,
        isAbilityActivation = true,
        abilitySourceCardTypes = cardTypes,
        isAbilitySourceOnBattlefield = sourceId in projected.getBaseState().getBattlefield(),
        controlsUnownedSource = cardComponent.ownerId != null && cardComponent.ownerId != payerId &&
            projected.getController(sourceId) == payerId,
        // Projected colors in any zone (ProjectedState.colorsOf): Mycosynth Lattice, devoid, printed.
        isAbilitySourceColorless = projected.colorsOf(sourceId).isEmpty(),
        subtypes = subtypes,
        isEquipAbilityActivation = ability?.isEquipAbility == true,
        isPowerUpActivation = ability?.isPowerUp == true,
        isClassLevelUpActivation = ability?.effect is com.wingedsheep.sdk.scripting.effects.LevelUpClassEffect,
        hasXInCost = manaCost?.hasX == true,
        costSymbols = manaCost?.symbols?.toSet().orEmpty(),
    )
}
