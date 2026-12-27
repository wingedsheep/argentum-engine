package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.partnerWith
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SilvarDevourerOfTheFree = card("Silvar, Devourer of the Free") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Cat Nightmare"
    power = 4
    toughness = 2
    oracleText = "Partner with Trynn, Champion of Freedom (When this creature enters, target player may put Trynn " +
        "into their hand from their library, then shuffle.)\n" +
        "Menace\n" +
        "Sacrifice a Human: Put a +1/+1 counter on Silvar. It gains indestructible until end of turn."

    partnerWith("Trynn, Champion of Freedom")

    keywords(Keyword.MENACE)

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype("Human"))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "15"
        artist = "Jesper Ejsing"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc9cbc83-b9e3-4a22-948b-5a71112154c1.jpg?1783931229"
        ruling("2020-04-17", "You can activate Silvar's last ability even if it already has indestructible. It'll still get a +1/+1 counter.")
    }
}
