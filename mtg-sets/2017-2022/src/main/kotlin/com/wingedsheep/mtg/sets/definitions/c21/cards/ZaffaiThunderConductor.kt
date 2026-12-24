package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val ZaffaiThunderConductor = card("Zaffai, Thunder Conductor") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Shaman"
    power = 1
    toughness = 4
    oracleText = "Magecraft — Whenever you cast or copy an instant or sorcery spell, scry 1. If that spell's mana " +
        "value is 5 or greater, create a 4/4 blue and red Elemental creature token. If that spell's mana " +
        "value is 10 or greater, Zaffai deals 10 damage to an opponent chosen at random."

    triggeredAbility {
        trigger = Triggers.you.castsOrCopies(GameObjectFilter.InstantOrSorcery)
        effect = Patterns.Library.scry(1) then Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.triggeringSpellManaValue(), ComparisonOperator.GTE, 5),
            Effects.CreateToken(
                power = 4,
                toughness = 4,
                colors = setOf(Color.BLUE, Color.RED),
                creatureTypes = setOf("Elemental"),
                imageUri = "https://cards.scryfall.io/normal/front/3/d/3d0b9b88-705e-4df0-8a93-3e240b81355b.jpg?1783927191",
            )
        ) then Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.triggeringSpellManaValue(), ComparisonOperator.GTE, 10),
            Effects.Pipeline {
                val opponent = selectTarget(Targets.Opponent, nonTargeting = true, atRandom = true)
                run(Effects.DealDamage(10, opponent.asTarget))
            },
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Dmitry Burmak"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/ea1ab937-8647-4c83-99d5-6a40dffa4c9b.jpg?1783927615"
        ruling("2021-04-16", "\"That spell's mana value\" refers to the spell that caused the ability to trigger, not the card you look at when you scry.")
        ruling("2021-04-16", "If an effect creates a copy of an instant or sorcery spell, this will also cause the magecraft ability to trigger.")
        ruling("2021-04-16", "For example, if you control Archmage Emeritus and cast an instant or sorcery spell, Archmage Emeritus's magecraft ability will trigger and you will draw a card.")
        ruling("2021-04-16", "If the instant or sorcery spell has {X} in its mana cost, X is the value chosen for X as the spell was cast.")
        ruling("2021-04-16", "Some effects instruct you to copy an instant or sorcery card in a zone other than the stack. These copies do not cause magecraft abilities to trigger. However, most effects that do this also allow you to cast the copy, and casting the copy will cause magecraft abilities to trigger.")
        ruling("2021-04-16", "If an effect creates multiple copies of an instant or sorcery spell, magecraft abilities trigger once for each copy created by the effect.")
        ruling("2021-04-16", "Each magecraft ability has a different effect, although they all have the same trigger condition, whenever you cast or copy an instant or sorcery spell.")
        ruling("2021-04-16", "The wrong card name was inadvertently included in Zaffai's printed rules text. The text above is correct and the full name of the card is Zaffai, Thunder Conductor.")
    }
}
