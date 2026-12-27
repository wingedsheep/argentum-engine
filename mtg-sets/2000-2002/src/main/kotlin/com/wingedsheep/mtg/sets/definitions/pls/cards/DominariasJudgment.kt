package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DominariasJudgment = card("Dominaria's Judgment") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Until end of turn, creatures you control gain protection from white if you control a Plains, from " +
        "blue if you control an Island, from black if you control a Swamp, from red if you control a " +
        "Mountain, and from green if you control a Forest."

    spell {
        val protections = listOf(
            Subtype.PLAINS to Color.WHITE,
            Subtype.ISLAND to Color.BLUE,
            Subtype.SWAMP to Color.BLACK,
            Subtype.MOUNTAIN to Color.RED,
            Subtype.FOREST to Color.GREEN
        )
        effect = Effects.Composite(protections.map { (landType, color) ->
            Effects.If(
                condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype(landType)),
                then = Effects.ForEachInGroup(
                    GroupFilter.AllCreaturesYouControl,
                    Effects.GrantProtectionFromColor(color, EffectTarget.IterationEntity)
                )
            )
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "4"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/9703d090-b415-48e2-8158-dd8fc57ecc50.jpg?1783945631"
    }
}
