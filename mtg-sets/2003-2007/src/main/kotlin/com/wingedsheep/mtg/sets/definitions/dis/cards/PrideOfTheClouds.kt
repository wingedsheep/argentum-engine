package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.forecast
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrideOfTheClouds = card("Pride of the Clouds") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Elemental Cat"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "This creature gets +1/+1 for each other creature on the battlefield with flying.\n" +
        "Forecast — {2}{W}{U}, Reveal this creature from your hand: Create a 1/1 white and blue Bird creature " +
        "token with flying. (Activate only during your upkeep and only once each turn.)"

    keywords(Keyword.FLYING)

    staticAbility {
        val otherFliers = DynamicAmounts.battlefield(
            Player.Each,
            GameObjectFilter.Creature.withKeyword(Keyword.FLYING).otherThan(EffectTarget.Self)
        ).count()
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = otherFliers,
            toughnessBonus = otherFliers
        )
    }

    forecast("{2}{W}{U}") {
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE, Color.BLUE),
            creatureTypes = setOf("Bird"),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/a/8/a813c741-d0d4-48cd-9bbf-8a04a544ce8e.jpg?1783933515"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "125"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ecc2a029-6e64-4b6d-9d82-afc319dbc57a.jpg?1783943396"
    }
}
