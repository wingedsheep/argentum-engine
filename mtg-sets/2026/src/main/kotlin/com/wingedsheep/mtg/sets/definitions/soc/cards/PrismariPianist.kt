package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val PrismariPianist = card("Prismari Pianist") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Djinn Bard"
    power = 2
    toughness = 1
    oracleText = "Whenever you cast an instant or sorcery spell, create a 1/1 blue and red Elemental creature " +
        "token. If that spell's mana value is 5 or greater, create three of those tokens instead."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.CreateToken(
            power = 1, toughness = 1,
            colors = setOf(Color.BLUE, Color.RED),
            creatureTypes = setOf("Elemental"),
            count = DynamicAmounts.conditional(
                Conditions.CompareAmounts(DynamicAmounts.triggeringSpellManaValue(), ComparisonOperator.GTE, 5),
                DynamicAmounts.fixed(3), DynamicAmounts.fixed(1)
            ),
            imageUri = "https://cards.scryfall.io/normal/front/2/2/222b8394-20e7-4808-8eec-cb048f548055.jpg?1783903569"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Izzy"
        flavorText = "He'd practiced his scales specifically for this moment."
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e3e5990-ad48-4be2-af8a-4ff77177758d.jpg?1783903854"
        ruling("2026-03-20", "For spells on the stack with {X} in their mana costs, use the value chosen for X to determine the spell's mana value.")
        ruling("2026-03-20", "Prismari Pianist's ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack without resolving.")
        ruling("2026-03-20", "A spell's mana value is determined only by its mana cost. Ignore any alternative costs, additional costs, cost increases, or cost reductions.")
    }
}
