package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val BounceChamber = card("Bounce Chamber") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Return a creature you don't control with the lowest toughness among creatures you don't control to its owner's hand. (If multiple creatures are tied, choose any one of them.)"

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.Pipeline {
            val others = GameObjectFilter.Creature.youDontControl()
            val lowest = DynamicAmounts.battlefield(Player.Each, others).minToughness()
            val candidates = gather(others.compareNumericProperty(CardNumericProperty.TOUGHNESS, ComparisonOperator.EQ, lowest))
            toHand(chooseExactly(1, candidates, prompt = "Return a creature with the lowest toughness"))
        }
    }

    metadata {
        attractionFaces = mapOf(
            "201a" to AttractionFace(setOf(2, 6), "https://cards.scryfall.io/normal/front/8/e/8e5985a9-2f9c-45b9-ac59-f29e7197b301.jpg?1783920525"),
            "201b" to AttractionFace(setOf(3, 6), "https://cards.scryfall.io/normal/front/c/d/cd8c158f-52be-4cb4-a0bd-1f6419a12da0.jpg?1783920525"),
            "201c" to AttractionFace(setOf(4, 6), "https://cards.scryfall.io/normal/front/7/5/756164bc-6d3a-4d0f-96b6-fd0ae9a5371e.jpg?1783920524"),
            "201d" to AttractionFace(setOf(5, 6), "https://cards.scryfall.io/normal/front/f/4/f45a818c-125a-48ac-9e3a-9502c69b9386.jpg?1783920524"),
        )
        rarity = Rarity.UNCOMMON
        collectorNumber = "201a"
        artist = "Dmitry Burmak"
        flavorText = "The Astrotorium bouncing record is three days, though setting it wasn't strictly intentional."
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e5985a9-2f9c-45b9-ac59-f29e7197b301.jpg?1783920525"
        ruling("2022-10-07", "Bounce Chamber doesn’t target any creature. Whichever creature has the least toughness as the ability resolves is the one that gets bounced. If there’s a tie, you choose one of them at that time.")
    }
}
