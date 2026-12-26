package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Vendetta = card("Vendetta") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target nonblack creature. It can't be regenerated. You lose life equal to that creature's toughness."

    spell {
        val creature = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.Destroy(creature, noRegenerate = true) then
            Effects.LoseLife(DynamicAmounts.toughnessOf(creature), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "170"
        artist = "Dan Frazier"
        flavorText = "Starke knew the voice was Takara's, but the venom was Volrath's."
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67ced38e-0f33-4bda-8e18-09f6ac03a3d7.jpg?1783945943"
    }
}
