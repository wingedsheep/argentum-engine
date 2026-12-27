package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkyHussar = card("Sky Hussar") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Human Knight"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, untap all creatures you control.\n" +
        "Forecast — Tap two untapped white and/or blue creatures you control, Reveal this card from your hand: " +
        "Draw a card. (Activate only during your upkeep and only once each turn.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.Untap(EffectTarget.IterationEntity)
        )
    }

    forecast(Costs.TapPermanents(2, GameObjectFilter.Creature.withAnyColor(Color.WHITE, Color.BLUE))) {
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "131"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a795ea0-5a8f-4dc2-863b-d3c00844d873.jpg?1783943394"
        ruling(
            "2024-01-12",
            "You can tap any two untapped white and/or blue creatures you control, including ones you haven't " +
                "controlled continuously since the beginning of your most recent turn, to pay the cost of Sky " +
                "Hussar's forecast ability."
        )
    }
}
