package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RootwaterAlligator = card("Rootwater Alligator") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Crocodile"
    power = 3
    toughness = 2
    oracleText = "Sacrifice a Forest: Regenerate this creature."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Land.withSubtype("Forest"))
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "122"
        artist = "Stephen Daniele"
        flavorText = "Subduing and skinning an alligator is the first rite of maturity adolescent merfolk must pass."
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a840bba-4725-45fd-885f-1b3d615dfa97.jpg?1783946503"
    }
}
