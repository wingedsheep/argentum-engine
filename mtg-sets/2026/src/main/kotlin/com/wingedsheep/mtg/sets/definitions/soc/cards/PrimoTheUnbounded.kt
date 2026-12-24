package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PrimoTheUnbounded = card("Primo, the Unbounded") {
    manaCost = "{X}{G}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Fractal Wolf"
    power = 0
    toughness = 0
    oracleText = "Trample\n" +
        "Primo enters with twice X +1/+1 counters on it.\n" +
        "Whenever one or more creatures you control with base power 0 deal combat damage to a player, " +
        "create a 0/0 green and blue Fractal creature token. Put a number of +1/+1 counters on it equal to " +
        "the damage dealt."

    keywords(Keyword.TRAMPLE)

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castX() * 2))

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.basePower(0)).dealCombatDamageToAPlayer()
        effect = Effects.CreateToken(
            power = 0, toughness = 0, count = 1,
            creatureTypes = setOf("Fractal"),
            colors = setOf(Color.GREEN, Color.BLUE),
            imageUri = "https://cards.scryfall.io/normal/front/8/b/8b5f1fdb-04df-4224-acb4-7819c37565f5.jpg?1783903564"
        ) then Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.triggerDamageAmount(),
            EffectTarget.PipelineTarget(CREATED_TOKENS, 0)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "Aldo Domínguez"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2d14b99-15e2-4e96-89a2-7e0ee5dc059f.jpg?1783903867"
        ruling("2026-03-20", "If a creature has a characteristic-defining ability that sets its power and toughness, indicated with a */* or similar in the power and toughness box, that ability is taken into account when determining its base power and toughness.")
        ruling("2026-03-20", "Normally, a creature's base power and toughness are the power and toughness printed on the card or, for a token, the power and toughness set by the effect that created it. If another effect sets a creature's power and toughness to specific numbers or values, those become its base power and toughness. If an effect modifies a creature's power and/or toughness without setting them, that is not included when determining its base power and toughness.")
        ruling("2026-03-20", "Some creatures have base power and toughness 0/0 and an ability that gives them a bonus based on some criteria. Those are not characteristic-defining abilities, and that ability doesn't change its base power and toughness.")
    }
}
