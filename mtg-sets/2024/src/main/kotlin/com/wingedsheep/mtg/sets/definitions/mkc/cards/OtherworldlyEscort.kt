package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.EntryCounter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OtherworldlyEscort = card("Otherworldly Escort") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Detective"
    power = 4
    toughness = 3
    oracleText = "Flash\n" +
        "When this creature dies, if it's not a Spirit, return it to the battlefield under its owner's " +
        "control with four charge counters on it. It's a Spirit Detective. (It's no longer a Human.)\n" +
        "{1}{W}, {T}, Remove a charge counter from this creature: Destroy target creature that dealt " +
        "damage to you this turn."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.Not(Conditions.SourceMatches(GameObjectFilter.Any.withSubtype("Spirit")))
        effect = Effects.Move(
            EffectTarget.Self, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD,
            entryCounters = listOf(EntryCounter(CounterType.CHARGE, count = DynamicAmounts.fixed(4))),
            // The types are words of this card, so they are named where text changes reach them.
            entersWith = EntersWithCharacteristics(creatureSubtypes = emptySet(), addedSubtypes = setOf(Subtype.SPIRIT, Subtype.DETECTIVE)),
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.CHARGE))
        val t = target(TargetFilter.Creature.dealtDamageToSourceControllerThisTurn())
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Artur Treffner"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b50bfde2-6c2d-403e-ab47-c932bcb2116d.jpg?1783913052"
    }
}
