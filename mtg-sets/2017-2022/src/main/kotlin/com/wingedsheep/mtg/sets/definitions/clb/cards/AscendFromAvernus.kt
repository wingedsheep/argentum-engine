package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AscendFromAvernus = card("Ascend from Avernus") {
    manaCost = "{X}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Return all creature and planeswalker cards with mana value X or less from your graveyard to the " +
        "battlefield. Exile Ascend from Avernus."

    spell {
        effect = Effects.Pipeline {
            val dead = gather(Zone.GRAVEYARD, filter = (GameObjectFilter.Creature or GameObjectFilter.Planeswalker).manaValueAtMostDynamic(DynamicAmounts.xValue()))
            move(dead, CardDestination.ToZone(Zone.BATTLEFIELD))
        } then Effects.Exile(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Bruce Brenneise"
        flavorText = "Smoke clogged the streets and rubble littered the ground, but sunlight shining on the long-lost towers of Elturel was still a beautiful sight."
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b26c05b-f166-40ab-9693-2129b4bf75e9.jpg?1783922821"
    }
}
