package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement

/**
 * This card as it is cast: the additional and alternative costs it prints, worded as the spell [cardId]
 * reads them. A card is a spell, with its text changed, before its costs are chosen and paid (CR 601.2a–b),
 * and changed words in them change what pays (CR 612.2). The same definition when nothing changes its text.
 *
 * Every way to offer, check, price or pay a cast starts from this instead of the registry's definition, so a
 * cost picked from an offer equals the one the cast finds. A cost another object gives the spell isn't in its
 * text (CR 612.3) and isn't in this definition either.
 *
 * All else stays printed. What allows a cast — `castRestrictions`, `conditionalFlash`, flashback's condition —
 * is read before the card is a spell (CR 601.3, 601.3d), and targets and effects have their own readers.
 */
fun CardDefinition.withCastingCostsOf(state: GameState, cardId: EntityId): CardDefinition =
    TextChanges.forSpell(state, cardId)?.let { withCastingCosts(it) } ?: this

private fun CardDefinition.withCastingCosts(text: TextReplacer): CardDefinition = copy(
    script = script.withCastingCosts(text),
    keywordAbilities = keywordAbilities.map { it.withCastingCost(text) },
    cardFaces = cardFaces.map { it.copy(script = it.script.withCastingCosts(text)) },
    backFace = backFace?.withCastingCosts(text),
)

private fun CardScript.withCastingCosts(text: TextReplacer): CardScript = copy(
    additionalCosts = additionalCosts.applyTextReplacement(text),
    selfAlternativeCost = selfAlternativeCost?.applyTextReplacement(text),
    spellEffect = when (val effect = spellEffect) {
        is ModalEffect -> effect.copy(
            modes = effect.modes.map { it.copy(additionalCosts = it.additionalCosts?.applyTextReplacement(text)) },
            additionalCostPerExtraMode = effect.additionalCostPerExtraMode?.applyTextReplacement(text),
        )
        else -> effect
    },
)

private fun KeywordAbility.withCastingCost(text: TextReplacer): KeywordAbility = when (this) {
    is KeywordAbility.Flashback -> copy(additionalCost = additionalCost?.applyTextReplacement(text))
    is KeywordAbility.Escape, is KeywordAbility.Evoke, is KeywordAbility.Bestow, is KeywordAbility.Blitz, is KeywordAbility.Warp,
    is KeywordAbility.Emerge, is KeywordAbility.OptionalAdditionalCost -> applyTextReplacement(text)
    else -> this
}
