package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BrokenVisage = card("Broken Visage") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target nonartifact attacking creature. It can't be regenerated. Create a black Spirit " +
        "creature token. Its power is equal to that creature's power and its toughness is equal to that " +
        "creature's toughness. Sacrifice the token at the beginning of the next end step."

    spell {
        val creature = target(TargetFilter(GameObjectFilter.Creature.nonartifact().attacking()))
        effect = Effects.Destroy(creature, noRegenerate = true) then Effects.CreateToken(
            power = 0,
            toughness = 0,
            dynamicPower = DynamicAmounts.powerOf(creature),
            dynamicToughness = DynamicAmounts.toughnessOf(creature),
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Spirit"),
            sacrificeAtStep = Step.END
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Mike Kimble"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9be199e7-feaa-4f23-b93c-3eab54a02e74.jpg?1783947293"
        ruling("2008-10-01", "The Spirit token has the power and toughness of the attacking creature as it last existed on the battlefield.")
        ruling("2004-10-04", "The token creature enters under your control regardless of who controlled the targeted creature.")
    }
}
