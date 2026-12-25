package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val VoidHelix = card("Void Helix") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Void Helix deals 5 damage to any target and you gain 5 life."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(5, t) then Effects.GainLife(5)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "674"
        artist = "Jeff Carpenter"
        flavorText = "\"Something good always comes out of something evil in the long run. It's a messy thing.\"\n—The Void"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef7ac731-b31e-4404-a3d5-fb865822958a.jpg?1783903058"
    }
}
