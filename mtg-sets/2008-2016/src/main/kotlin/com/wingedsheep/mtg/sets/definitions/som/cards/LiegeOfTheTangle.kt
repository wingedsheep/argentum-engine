package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Liege of the Tangle
 * {6}{G}{G}
 * Creature — Elemental
 * 8/8
 *
 * Trample
 * Whenever this creature deals combat damage to a player, you may choose any number of target
 * lands you control and put an awakening counter on each of them. Each of those lands is an 8/8
 * green Elemental creature for as long as it has an awakening counter on it. They're still lands.
 *
 * "You may choose any number" is an unlimited target list whose minimum is zero — choosing none is
 * the decline. Each chosen land gets its counter and then a [Duration.WhileAffectedHasCounter]
 * animation keyed to [CounterType.AWAKENING]: the effect's affected set is the land itself, captured
 * at resolution, so it outlives the Liege (ruling), ends one-way once the counter is removed (CR
 * 611.2b), and an awakening counter moved onto another land doesn't animate the recipient (ruling).
 * Only CREATURE is added, so each land keeps its land type and land subtypes.
 */
val LiegeOfTheTangle = card("Liege of the Tangle") {
    manaCost = "{6}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 8
    toughness = 8
    oracleText = "Trample\n" +
        "Whenever this creature deals combat damage to a player, you may choose any number of target " +
        "lands you control and put an awakening counter on each of them. Each of those lands is an 8/8 " +
        "green Elemental creature for as long as it has an awakening counter on it. They're still lands."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        targets(TargetFilter.LandYouControl, unlimited = true)
        effect = Effects.ForEachTarget(
            Effects.AddCounters(CounterType.AWAKENING, 1, EffectTarget.ContextTarget(0)) then
                Effects.BecomeCreature(
                    target = EffectTarget.ContextTarget(0),
                    power = 8,
                    toughness = 8,
                    creatureTypes = setOf("Elemental"),
                    colors = setOf(Color.GREEN.name),
                    duration = Duration.WhileAffectedHasCounter(CounterType.AWAKENING),
                )
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "123"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7fc5b67-f521-4ba4-a10f-103e8b6af688.jpg?1783941717"
        ruling(
            "2020-08-07",
            "Whether an affected land remains an 8/8 green Elemental creature depends only on whether it still has an awakening counter on it, not on whether Liege of the Tangle is still on the battlefield.",
        )
        ruling(
            "2020-08-07",
            "If an awakening counter is moved from an affected land to another land, this doesn't cause the recipient to be affected by Liege of the Tangle's ability.",
        )
    }
}
