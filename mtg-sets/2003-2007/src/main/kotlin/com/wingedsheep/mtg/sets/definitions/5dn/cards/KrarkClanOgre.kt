package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KrarkClanOgre = card("Krark-Clan Ogre") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre"
    power = 3
    toughness = 3
    oracleText = "{R}, Sacrifice an artifact: Target creature can't block this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Sacrifice(GameObjectFilter.Artifact))
        val t = target(TargetFilter.Creature)
        effect = Effects.CantBlock(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "Paolo Parente"
        flavorText = "The Krark Clan believes it's caught an ogre. The ogre believes he's caught seven goblins."
        imageUri = "https://cards.scryfall.io/normal/front/6/4/649f561c-0b90-4f1d-a003-bab351632bd3.jpg?1783944394"
    }
}
