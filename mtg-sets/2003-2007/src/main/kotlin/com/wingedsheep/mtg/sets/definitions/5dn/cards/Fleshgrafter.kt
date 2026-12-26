package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Fleshgrafter = card("Fleshgrafter") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warrior"
    power = 2
    toughness = 2
    oracleText = "Discard an artifact card: This creature gets +2/+2 until end of turn."

    activatedAbility {
        cost = Costs.Discard(GameObjectFilter.Artifact)
        effect = Effects.ModifyStats(2, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "Jim Murray"
        flavorText = "Necrogen enflames certain emotional centers in the Morioks' brains: hate, aggression, and especially greed."
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01095217-bc33-4d71-bf10-2ead9f8ebd25.jpg?1783944398"
    }
}
