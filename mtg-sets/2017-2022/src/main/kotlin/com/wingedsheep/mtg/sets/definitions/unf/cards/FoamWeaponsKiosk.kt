package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FoamWeaponsKiosk = card("Foam Weapons Kiosk") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Put a +1/+1 counter on target creature you control. That creature gains vigilance until end of turn."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        val creature = target(TargetFilter.Creature.youControl())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature) then
            Effects.GrantKeyword(Keyword.VIGILANCE, creature)
    }

    metadata {
        attractionFaces = mapOf(
            "211a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/e/9/e9456ca6-a721-4b61-8afb-19d811f21a3c.jpg?1783920508"),
            "211b" to AttractionFace(setOf(3, 6), "https://cards.scryfall.io/normal/front/b/6/b6c57f5f-2a7c-4d85-a06a-0692a8b71989.jpg?1783920507"),
            "211c" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/d/9/d9f1a5df-2279-49f3-a658-865565d6464d.jpg?1783920506"),
            "211d" to AttractionFace(setOf(5, 6), "https://cards.scryfall.io/normal/front/3/a/3a2c9aa0-1f1b-481b-acd2-718a1813c91a.jpg?1783920508"),
        )
        rarity = Rarity.COMMON
        collectorNumber = "211a"
        artist = "Matt Gaser"
        flavorText = "Nothing is safe in the hands of an eight-year-old."
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9456ca6-a721-4b61-8afb-19d811f21a3c.jpg?1783920508"
    }
}
