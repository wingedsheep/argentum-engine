package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StormOfSteel = card("Storm of Steel") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Storm of Steel deals 2 damage to each of one or two targets."

    spell {
        target(AnyTarget(count = 2, minCount = 1))
        effect = Effects.ForEachTarget(Effects.DealDamage(2, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "120"
        artist = "Thomas Chamberlain-Keen"
        flavorText = "Raphael loves this stuff. There's a flash as his shuriken come out. The toughs don't even see that. Too bad."
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18836218-292e-4217-b040-2658cea94a29.jpg?1783904134"
    }
}
