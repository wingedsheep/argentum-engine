package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

val Trenchpost = card("Trenchpost") {
    colorIdentity = ""
    typeLine = "Land — Locus"
    oracleText = "{T}: Add {C}.\n" +
        "{3}, {T}: Target player mills a card for each Locus you control."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val t = target(Targets.Player)
        effect = Patterns.Library.mill(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Locus")).count(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Carlos Palma Cruchaga"
        flavorText = "What once watched from among the clouds now lies buried and forgotten beneath an artificial sky."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4afcabf8-8f84-489d-8496-5bec55b351bd.jpg?1783911414"
    }
}
