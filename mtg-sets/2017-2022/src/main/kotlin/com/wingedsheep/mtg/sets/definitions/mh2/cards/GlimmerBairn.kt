package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GlimmerBairn = card("Glimmer Bairn") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ouphe"
    power = 1
    toughness = 2
    oracleText = "Sacrifice a token: This creature gets +2/+2 until end of turn."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Token)
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "163"
        artist = "Nils Hamm"
        flavorText = "\"Tricks and treats, souls and sweets! On wooded path, whom shall we meet?\""
        imageUri = "https://cards.scryfall.io/normal/front/0/3/03250752-bd85-485a-b19a-fa344c4ffd50.jpg?1783926830"
    }
}
