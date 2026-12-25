package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Skyshaper = card("Skyshaper") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Sacrifice this artifact: Creatures you control gain flying until end of turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "137"
        artist = "Donato Giancola"
        flavorText = "\"It'll get us to the portal, but I can't guarantee what it'll do to the ship.\"\n—Hanna, *Weatherlight* navigator"
        imageUri = "https://cards.scryfall.io/normal/front/2/3/234ed934-6ea7-41f6-bd13-3df8662a3a1d.jpg?1783946499"
    }
}
