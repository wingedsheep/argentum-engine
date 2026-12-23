package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EronTheRelentless = card("Eron the Relentless") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Rogue"
    power = 5
    toughness = 2
    oracleText = "Haste\n" +
        "{R}{R}{R}: Regenerate Eron."

    keywords(Keyword.HASTE)

    activatedAbility {
        cost = Costs.Mana("{R}{R}{R}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "73"
        artist = "Christopher Rush"
        flavorText = "\"Eron would be much less of a hassle if only he were mortal.\"\n—Reyhan, Samite Alchemist"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6329bd9-1e03-43e6-b50b-8abe1356ffcc.jpg?1783947283"
    }
}
