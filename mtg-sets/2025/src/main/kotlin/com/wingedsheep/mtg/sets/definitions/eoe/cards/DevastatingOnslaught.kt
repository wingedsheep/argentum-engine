package com.wingedsheep.mtg.sets.definitions.eoe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Devastating Onslaught
 * {X}{X}{R}
 * Sorcery
 *
 * Create X tokens that are copies of target artifact or creature you control.
 * Those tokens gain haste until end of turn. Sacrifice them at the beginning
 * of the next end step.
 *
 * Neither the haste nor the sacrifice is part of what the tokens copy: haste is granted to the created
 * tokens for the turn, and the sacrifice is a delayed trigger that works whatever they lose.
 */
val DevastatingOnslaught = card("Devastating Onslaught") {
    manaCost = "{X}{X}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Create X tokens that are copies of target artifact or creature you control. " +
        "Those tokens gain haste until end of turn. Sacrifice them at the beginning of the next end step."

    spell {
        val t = target(TargetFilter.CreatureOrArtifact.youControl())
        effect = Effects.CreateTokenCopyOfTarget(
            target = t,
            count = DynamicAmounts.xValue(),
            sacrificeAtStep = Step.END,
        ) then Effects.ForEachInCollection(
            CollectionSlot.CreatedTokens,
            Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "132"
        artist = "Chris Seaman"
        flavorText = "\"Adapt to this, you bug-eyed planet-squatters!\"\n—Admiral Scargruf, Kavaron Memorial Navy"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc779971-24e2-46a8-86be-16f0b244a3d2.jpg?1752947086"

        ruling("2025-07-25", "Any enters abilities of the copied permanent will trigger when the tokens enter. Any \"as [this permanent] enters\" or \"[this permanent] enters with\" abilities of the copied permanent will also work.")
        ruling("2025-07-25", "The tokens copy exactly what was printed on the original permanent and nothing else (unless that permanent is itself copying something else). They don't copy whether that permanent is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on. If the permanent is a Vehicle, the copies are not crewed. If it is an Equipment, the copies are not attached to any creature.")
        ruling("2025-07-25", "If the copied permanent is a token, the tokens that are created copy the original characteristics of that token as stated by the effect that created the token.")
        ruling("2025-07-25", "If the copied permanent is copying something else, then the tokens enter as whatever that permanent copied.")
    }
}
