package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BalloonStand = card("Balloon Stand") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Choose one.\n" +
        "• Create a 1/1 red Balloon creature token with flying.\n" +
        "• Sacrifice a Balloon. If you do, target creature gains flying until end of turn."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.Modal(
            modes = listOf(
                Mode.noTarget(Effects.CreateToken(
                    power = 1, toughness = 1, colors = setOf(Color.RED),
                    creatureTypes = setOf("Balloon"), keywords = setOf(Keyword.FLYING)
                )),
                mode("Sacrifice a Balloon. If you do, target creature gains flying until end of turn.") {
                    val creature = target(TargetFilter.Creature)
                    effect = Effects.IfYouDo(
                        Effects.SacrificeOwn(GameObjectFilter.Permanent.withSubtype("Balloon")),
                        Effects.GrantKeyword(Keyword.FLYING, creature),
                        successCriterion = SuccessCriterion.PermanentsSacrificed
                    )
                }
            )
        )
    }

    metadata {
        attractionFaces = mapOf(
            "200a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/2/e/2e9eaed8-e956-4fb2-a23d-3d442cd2fa5c.jpg?1783920526"),
            "200b" to AttractionFace(setOf(3, 6), "https://cards.scryfall.io/normal/front/7/4/7412ea3f-646c-41bd-be94-cf2a2c0cee14.jpg?1783920526"),
            "200c" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/4/1/41a7de59-f3d4-4092-b23d-0e519a108ced.jpg?1783920526"),
            "200d" to AttractionFace(setOf(5, 6), "https://cards.scryfall.io/normal/front/2/6/26bb8928-8178-439b-803e-35f5681b8ff4.jpg?1783920526"),
        )
        rarity = Rarity.UNCOMMON
        collectorNumber = "200a"
        artist = "Jakub Kasper"
        flavorText = "Buy enough balloons and it turns into a ride."
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e9eaed8-e956-4fb2-a23d-3d442cd2fa5c.jpg?1783920526"
    }
}
