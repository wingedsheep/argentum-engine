package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters

val LifebloodHydra = card("Lifeblood Hydra") {
    manaCost = "{X}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Hydra"
    power = 0
    toughness = 0
    oracleText = "Trample\n" +
        "This creature enters with X +1/+1 counters on it.\n" +
        "When this creature dies, you gain life and draw cards equal to its power."

    keywords(Keyword.TRAMPLE)

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.xValue()))

    triggeredAbility {
        trigger = Triggers.self.dies()
        val power = DynamicAmounts.triggeringPower()
        effect = Effects.GainLife(power) then Effects.DrawCards(power)
        description = "When this creature dies, you gain life and draw cards equal to its power."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Alex Horley-Orlandelli"
        flavorText = "Pharika has written her secrets on its bones so that only the worthy may discover them."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/5514bc19-5b1b-420b-ab43-fde15a4ee446.jpg?1783938864"
        ruling("2014-11-07", "Use Lifeblood Hydra's power when it died (including any +1/+1 counters it had) to determine how much life to gain and how many cards to draw.")
    }
}
