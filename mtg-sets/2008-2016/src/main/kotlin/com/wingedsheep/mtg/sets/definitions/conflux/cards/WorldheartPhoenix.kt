package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones

/**
 * Worldheart Phoenix
 * {3}{R}
 * Creature — Phoenix
 * 2/2
 * Flying
 * You may cast this card from your graveyard by paying {W}{U}{B}{R}{G} rather than paying its mana
 * cost. If you do, it enters with two +1/+1 counters on it.
 *
 * The graveyard cast is the card's own priced permission ([MayCastSelfFromZones.alternativeManaCost]);
 * "if you do" is [Conditions.SelfZoneCostWasPaid], so a graveyard cast through another permission
 * (Muldrotha) pays {3}{R} and gets no counters.
 */
val WorldheartPhoenix = card("Worldheart Phoenix") {
    manaCost = "{3}{R}"
    typeLine = "Creature — Phoenix"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "You may cast this card from your graveyard by paying {W}{U}{B}{R}{G} rather than paying its mana cost. " +
        "If you do, it enters with two +1/+1 counters on it."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            alternativeManaCost = ManaCost.parse("{W}{U}{B}{R}{G}"),
        )
    }

    replacementEffect(EntersWithCounters(
        counterType = CounterType.PLUS_ONE_PLUS_ONE,
        count = 2,
        selfOnly = true,
        condition = Conditions.SelfZoneCostWasPaid,
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73922629-5e85-451f-8ad6-4c8a60aab935.jpg?1783942477"
        ruling(
            "2009-02-01",
            "Casting Worldheart Phoenix from your graveyard by paying its alternative cost doesn't change when you " +
                "can cast it. You can cast it only at the normal time you could cast a creature spell."
        )
        ruling("2009-02-01", "If you cast Worldheart Phoenix this way, it is a spell and can be countered.")
    }
}
