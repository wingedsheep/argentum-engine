package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CityOfTraitors = card("City of Traitors") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "When you play another land, sacrifice this land.\n" +
        "{T}: Add {C}{C}."

    triggeredAbility {
        trigger = Triggers.you.playsLand(excludeSelf = true)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(2)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Kev Walker"
        flavorText = "\"While we fought, the *il* surrendered.\"\n—Oracle *en*-Vec"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7a8b6b8-b95f-4014-b17a-a6d44d965995.jpg?1783946497"
        ruling("2004-10-04", "City of Traitors does not trigger on lands that are put onto the battlefield without playing them.")
        ruling("2004-10-04", "City of Traitors does not trigger on itself being played.")
    }
}
