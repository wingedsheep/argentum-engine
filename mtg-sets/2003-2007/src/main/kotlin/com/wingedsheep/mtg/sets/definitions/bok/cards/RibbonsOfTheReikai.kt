package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val RibbonsOfTheReikai = card("Ribbons of the Reikai") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery — Arcane"
    oracleText = "Draw a card for each Spirit you control."

    spell {
        effect = Effects.DrawCards(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype("Spirit")).count()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "50"
        artist = "Martina Pilcerova"
        flavorText = "\"If wisdom is a river, then we cup our hands, reach in, and drink from it in sips. The kami, however, are like fish, swimming, breathing, surrounded in its presence.\"\n—Dosan the Falling Leaf"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7a3b0da-026e-4ea9-8035-38c909e5f9a4.jpg?1783944203"
    }
}
