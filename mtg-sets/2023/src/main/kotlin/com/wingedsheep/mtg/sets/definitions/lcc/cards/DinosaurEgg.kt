package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.evolve
import com.wingedsheep.sdk.model.Rarity

val DinosaurEgg = card("Dinosaur Egg") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dinosaur Egg"
    power = 0
    toughness = 3
    oracleText = "Evolve (Whenever a creature you control enters, if that creature has greater power or toughness " +
        "than this creature, put a +1/+1 counter on this creature.)\n" +
        "When this creature dies, you may discover X, where X is its toughness."

    evolve()

    triggeredAbility {
        trigger = Triggers.self.dies()
        optional = true
        effect = Effects.Discover(DynamicAmounts.triggeringToughness())
        description = "When this creature dies, you may discover X, where X is its toughness."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Alessandra Pisano"
        flavorText = "The Oltec revere dinosaurs as living remnants of the bygone Fourth Age."
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9afdb38b-cdb4-4f64-8fc7-2df666a9db1b.jpg?1783913908"
    }
}
