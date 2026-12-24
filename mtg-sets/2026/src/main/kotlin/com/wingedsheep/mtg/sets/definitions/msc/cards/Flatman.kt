package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Flatman = card("Flatman") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 1
    toughness = 10
    oracleText = "Origami-Fu — {2}{G}: Switch Flatman's power and toughness until end of turn."

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        effect = Effects.SwitchPowerToughness(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "721"
        artist = "Aniekan Udofia"
        flavorText = "\"Name's Flatman. I'm the deputy leader of the Great Lakes Avengers! And I need answers!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b3e0339-f54b-41a9-ac80-8d58a61ef5b9.jpg?1783903039"
    }
}
