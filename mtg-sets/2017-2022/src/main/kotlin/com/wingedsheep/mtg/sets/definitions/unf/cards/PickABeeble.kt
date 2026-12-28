package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PickABeeble = card("Pick-a-Beeble") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Roll a six-sided die. Put a number of luck counters on Pick-a-Beeble equal to the result and create a Treasure token. Then if there are six or more luck counters on Pick-a-Beeble, claim the prize!\n" +
        "Prize — Create two Treasure tokens, then sacrifice Pick-a-Beeble and open an Attraction."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.RollDice(storeTotalAs = "luck") then
            Effects.AddDynamicCounters(CounterType.LUCK, DynamicAmounts.storedNumber("luck"), EffectTarget.Self) then
            Effects.CreateTreasure() then
            Effects.If(
                Conditions.CompareAmounts(DynamicAmounts.countersOnSelf(CounterType.LUCK), ComparisonOperator.GTE, 6),
                Effects.ClaimPrize() then Effects.CreateTreasure(2) then
                    Effects.SacrificeTarget(EffectTarget.Self) then Effects.OpenAttraction()
            )
    }

    metadata {
        attractionFaces = mapOf(
            "223a" to AttractionFace(setOf(2, 3, 6), "https://cards.scryfall.io/normal/front/8/f/8f1f5d3f-7702-4446-a672-d149053abcc5.jpg?1783920493"),
            "223b" to AttractionFace(setOf(2, 4, 6), "https://cards.scryfall.io/normal/front/b/c/bcfdd446-3618-44dd-9521-2e223c8ccae3.jpg?1783920490"),
            "223c" to AttractionFace(setOf(2, 5, 6), "https://cards.scryfall.io/normal/front/3/3/334d1755-a875-42eb-91f8-a7a90ecce367.jpg?1783920490"),
            "223d" to AttractionFace(setOf(3, 4, 6), "https://cards.scryfall.io/normal/front/c/a/caa86716-5f94-4943-8dc3-56d760e2eff6.jpg?1783920490"),
            "223e" to AttractionFace(setOf(3, 5, 6), "https://cards.scryfall.io/normal/front/4/f/4f97ddf7-c394-48c2-95e5-751df20befea.jpg?1783920489"),
            "223f" to AttractionFace(setOf(4, 5, 6), "https://cards.scryfall.io/normal/front/a/1/a18088e7-9bad-40d1-af40-d9a65847d1cd.jpg?1783920489"),
        )
        rarity = Rarity.COMMON
        collectorNumber = "223a"
        artist = "Dave Greco"
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f1f5d3f-7702-4446-a672-d149053abcc5.jpg?1783920493"
    }
}
