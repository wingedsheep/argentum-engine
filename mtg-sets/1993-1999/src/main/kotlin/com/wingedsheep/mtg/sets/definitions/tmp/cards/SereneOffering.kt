package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SereneOffering = card("Serene Offering") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Destroy target enchantment. You gain life equal to its mana value."

    spell {
        val t = target(TargetFilter.Enchantment)
        effect = Effects.Destroy(t) then Effects.GainLife(DynamicAmounts.manaValueOf(t))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "40"
        artist = "Paolo Parente"
        flavorText = "\"A sacrifice made in peace is worth a dozen made in panic.\"\n—Orim, Samite healer"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c0b3795-7f30-4c61-b5d8-f238055d6be1.jpg?1783946661"
    }
}
