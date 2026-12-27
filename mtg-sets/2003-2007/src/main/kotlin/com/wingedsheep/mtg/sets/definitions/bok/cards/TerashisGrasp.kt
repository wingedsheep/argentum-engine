package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TerashisGrasp = card("Terashi's Grasp") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery — Arcane"
    oracleText = "Destroy target artifact or enchantment. You gain life equal to its mana value."

    spell {
        val t = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.Destroy(t) then Effects.GainLife(DynamicAmounts.manaValueOf(t))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "26"
        artist = "Mark Tedin"
        flavorText = "\"The jeweler, the potter, the smith . . . They all imbue a bit of their souls into their creations. The kami destroy that crafted mortal shell and absorb the soul within.\"\n—Noboru, master kitemaker"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a63cfebd-8cab-48b4-814a-4d8751dd1b57.jpg?1783944210"
    }
}
