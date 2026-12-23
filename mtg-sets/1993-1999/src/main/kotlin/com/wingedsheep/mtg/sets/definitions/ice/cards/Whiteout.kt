package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Whiteout = card("Whiteout") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "All creatures lose flying until end of turn.\n" +
        "Sacrifice a snow land: Return this card from your graveyard to your hand."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.RemoveKeyword(Keyword.FLYING, EffectTarget.IterationEntity)
        )
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Land.snow())
        activateFromZone = Zone.GRAVEYARD
        effect = Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "275"
        artist = "NéNé Thomas"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a8645e4f-eaa8-4420-a6a3-eb53c311fab1.jpg?1783947469"
    }
}
