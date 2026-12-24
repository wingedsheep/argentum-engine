package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val VoraciousBibliophile = card("Voracious Bibliophile") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Dragon"
    power = 3
    toughness = 3
    oracleText = "Flying, vigilance\n" +
        "Whenever you cast a spell with one or more targets, draw that many cards."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.casts()
        triggerRestriction = Conditions.CompareAmounts(
            DynamicAmounts.triggeringSpellTargetCount(), ComparisonOperator.GTE, 1
        )
        effect = Effects.DrawCards(DynamicAmounts.triggeringSpellTargetCount())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Camille Alquier"
        flavorText = "Finding all of the lost Jeskai archives was merely the first step to restoration. Wresting them from their draconic keeper proved much more challenging."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77d2c30b-3130-4d9d-bd3d-484fe6dc306d.jpg?1783907179"
        ruling("2025-04-04", "An Aura spell requires a target, as defined by its enchant ability.")
    }
}
