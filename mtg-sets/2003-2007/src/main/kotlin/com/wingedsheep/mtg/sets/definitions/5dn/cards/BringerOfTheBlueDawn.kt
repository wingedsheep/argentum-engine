package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val BringerOfTheBlueDawn = card("Bringer of the Blue Dawn") {
    manaCost = "{7}{U}{U}"
    colorIdentity = "WUBRG"
    typeLine = "Creature — Bringer"
    power = 5
    toughness = 5
    oracleText = "You may pay {W}{U}{B}{R}{G} rather than pay this spell's mana cost.\n" +
        "Trample\n" +
        "At the beginning of your upkeep, you may draw two cards."

    selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{W}{U}{B}{R}{G}"))

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.DrawCards(2))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "26"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45dc82a0-f054-4614-a7b9-4c5a7c9d2a77.jpg?1783944405"
    }
}
