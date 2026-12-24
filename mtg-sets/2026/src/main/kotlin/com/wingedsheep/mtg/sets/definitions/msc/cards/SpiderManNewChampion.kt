package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SpiderManNewChampion = card("Spider-Man, New Champion") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Spider Human Hero"
    power = 3
    toughness = 3
    oracleText = "Reach\n" +
        "Whenever you discard one or more cards, Spider-Man deals that much damage to any target."

    keywords(Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.you.discards(batch = true)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.triggerDiscardCount(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "705"
        artist = "Riccardo Federici"
        flavorText = "\"I'm not an Avenger. I'm not Peter. I'm just a kid in a mask doing the best I can. But I'll never give up on anyone that needs me. I'm Miles Morales. And I'm Spider-Man.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc90f14c-9289-4284-bc89-e0df8e03152b.jpg?1783903044"
    }
}
