package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OrcishCannoneers = card("Orcish Cannoneers") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc Warrior"
    power = 1
    toughness = 3
    oracleText = "{T}: This creature deals 2 damage to any target and 3 damage to you."

    activatedAbility {
        cost = Costs.Tap
        val recipient = target(Targets.Any)
        effect = Effects.DealDamage(2, recipient) then Effects.DealDamage(3, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "205"
        artist = "Dan Frazier"
        flavorText = "\"It's a thankless job, and you'll probably die in an explosion. But the pay is pretty good.\"\n—Toothlicker Harj, Orcish Captain"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4309a2f-27f5-4652-b0b4-6a6119436f75.jpg?1783947485"
    }
}
