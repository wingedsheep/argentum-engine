package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spell Contortion
 * {2}{U}
 * Instant
 *
 * Multikicker {1}{U}
 * Counter target spell unless its controller pays {2}. Draw a card for each time Spell Contortion
 * was kicked.
 *
 * Mana Leak's soft counter followed by a draw sized by the multikicker count recorded under
 * [ChoiceSlot.KICKED]. The draw happens whether or not {2} was paid.
 */
val SpellContortion = card("Spell Contortion") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Multikicker {1}{U} (You may pay an additional {1}{U} any number of times as you cast this spell.)\n" +
        "Counter target spell unless its controller pays {2}. Draw a card for each time Spell Contortion was kicked."

    keywordAbility(KeywordAbility.multikicker("{1}{U}"))

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{2}") then
            Effects.DrawCards(DynamicAmounts.castChoice(ChoiceSlot.KICKED))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b748d8b-898f-4b55-bc33-f5bbbc823c45.jpg"
    }
}
