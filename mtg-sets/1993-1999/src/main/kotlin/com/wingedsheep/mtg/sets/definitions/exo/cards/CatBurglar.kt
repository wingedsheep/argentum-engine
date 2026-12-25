package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val CatBurglar = card("Cat Burglar") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Kor Rogue Minion"
    power = 2
    toughness = 2
    oracleText = "{2}{B}, {T}: Target player discards a card. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{B}"), Costs.Tap)
        val t = target(Targets.Player)
        effect = Patterns.Hand.discardCards(1, t)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "DiTerlizzi"
        flavorText = "The *il*-Kor no longer roam the open plains, but they are still hunters."
        imageUri = "https://cards.scryfall.io/normal/front/9/4/947109f9-7035-4a2a-bbc2-a2958f8c5d01.jpg?1783946520"
    }
}
