package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheVisionAndScarletWitch = card("The Vision and Scarlet Witch") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Artifact Creature — Mutant Hero"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever you cast a spell, add {R} and put a +1/+1 counter on The Vision and Scarlet Witch."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts()
        effect = Effects.AddMana(Color.RED) then Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "707"
        artist = "Tyler Walpole"
        flavorText = "No matter how many times they are disassembled, teleported, or possessed, their love always brings them back together."
        imageUri = "https://cards.scryfall.io/normal/front/9/3/930afb5f-54b7-4cca-8c28-3e48938f3a43.jpg?1783903042"
    }
}
