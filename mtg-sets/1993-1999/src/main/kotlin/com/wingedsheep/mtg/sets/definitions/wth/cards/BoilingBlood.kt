package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BoilingBlood = card("Boiling Blood") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target creature attacks this turn if able.\n" +
        "Draw a card."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.MarkMustAttackThisTurn(creature) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "92"
        artist = "Cliff Nielsen"
        flavorText = "Your father has no horns!\nYour mother wears a bell!\nYou drink the milk of goats!\n—Talruum taunts"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3fcb85b6-ab5a-40db-aaae-555315f32877.jpg?1783946728"
    }
}
