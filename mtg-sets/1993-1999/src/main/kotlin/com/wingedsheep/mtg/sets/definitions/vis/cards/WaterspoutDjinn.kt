package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val WaterspoutDjinn = card("Waterspout Djinn") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Djinn"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, sacrifice this creature unless you return an untapped Island you " +
        "control to its owner's hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.ReturnToHand(GameObjectFilter.Land.withSubtype(Subtype.ISLAND).untapped()),
            suffer = SacrificeSelfEffect
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Thomas Gianni"
        flavorText = "\"Fly us higher, out of its storm.\"\n—Sisay, Captain of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/6946a75e-e9d1-4a56-86d1-dd81f7b1b125.jpg?1783946996"
        ruling("2004-10-04", "You choose a land to return and return it during resolution of the upkeep triggered ability. This means if you have two Waterspout Djinns, they must each return different Islands.")
    }
}
