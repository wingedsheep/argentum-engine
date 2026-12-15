package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

/**
 * Deadly Grub
 * {2}{B}
 * Creature — Insect
 * 3/1
 * Vanishing 3
 * When this creature dies, if it had no time counters on it, create a 6/1 green Insect creature
 * token with shroud.
 *
 * The time counters are the ones it had as it died, whatever killed it: dying in response to
 * vanishing's sacrifice counts (the same shape as Chronozoa).
 */
val DeadlyGrub = card("Deadly Grub") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Insect"
    power = 3
    toughness = 1
    oracleText = "Vanishing 3 (This creature enters with three time counters on it. At the beginning of your upkeep, remove a time counter from it. When the last is removed, sacrifice it.)\n" +
        "When this creature dies, if it had no time counters on it, create a 6/1 green Insect creature token with shroud. (It can't be the target of spells or abilities.)"

    keywordAbility(KeywordAbility.vanishing(3))

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.lastKnownSourceCounters(CounterType.TIME), ComparisonOperator.EQ, 0
        )
        effect = Effects.CreateToken(
            power = 6,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Insect"),
            keywords = setOf(Keyword.SHROUD),
        )
        description = "When this creature dies, if it had no time counters on it, create a 6/1 green Insect creature token with shroud."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "E. M. Gist"
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cde915a3-9c85-4365-bab9-87d446f85794.jpg?1783943155"
        ruling("2007-02-01", "The ability checks to see if Deadly Grub had no time counters on it at the time it was put into a graveyard from the battlefield. This doesn't necessarily mean it must have been sacrificed due to vanishing; it could have been put into the graveyard some other way (say, while the sacrifice ability of vanishing is on the stack).")
    }
}
