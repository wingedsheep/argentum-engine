package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlorbianBuddy = card("Blorbian Buddy") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Alien Guest"
    power = 1
    toughness = 1
    oracleText = "Trample\n" +
        "{G}, {T}: You get {TK} (a ticket counter)."

    keywords(Keyword.TRAMPLE)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "131"
        artist = "Ernanda Souza"
        flavorText = "When Captain Nebula tragically destroyed the planet Blorb-12 in a parking accident, Myra compensated the survivors with lifetime passes."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8de9fc5-9d0b-456b-8ce4-90e6d76f3838.jpg?1783920558"
        ruling("2022-10-07", "The last ability gives you a ticket counter, but it doesn’t enable you to put a sticker on anything. That ticket can be spent if another effect later allows you to put a sticker on something.")
    }
}
