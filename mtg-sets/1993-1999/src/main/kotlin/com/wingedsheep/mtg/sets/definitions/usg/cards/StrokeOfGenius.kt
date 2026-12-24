package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val StrokeOfGenius = card("Stroke of Genius") {
    manaCost = "{X}{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target player draws X cards."

    spell {
        val t = target(Targets.Player)
        effect = Effects.DrawCards(DynamicAmounts.xValue(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Stephen Daniele"
        flavorText = "After a hundred failed experiments, Urza was stunned to find that common silver passed through the portal undamaged. He immediately designed a golem made of the metal."
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e977755-8ea4-4a8b-90c4-dd175321e05d.jpg?1783946354"
    }
}
