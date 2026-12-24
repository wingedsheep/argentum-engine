package com.wingedsheep.mtg.sets.definitions.inv.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Teferi's Response
 * {1}{U}
 * Instant
 * Counter target spell or ability an opponent controls that targets a land you control.
 * If a permanent's ability is countered this way, destroy that permanent.
 * Draw two cards.
 */
val TeferisResponse = card("Teferi's Response") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell or ability an opponent controls that targets a land you control. " +
        "If a permanent's ability is countered this way, destroy that permanent.\n" +
        "Draw two cards."

    spell {
        target(TargetFilter.SpellOrAbilityOnStack.targetsMatching(GameObjectFilter.Land.youControl()).opponentControls())
        // Destroy the source permanent BEFORE countering — at this point the stack
        // entity still carries its ability component so we can read sourceId.
        effect = Effects.Destroy(EffectTarget.SourceOfAbility()) then
            Effects.CounterSpellOrAbility() then
            Effects.DrawCards(2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "78"
        artist = "Scott Bailey"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3bb2df8-c559-4a34-83b0-d48fbc694cc8.jpg?1562944007"
    }
}
