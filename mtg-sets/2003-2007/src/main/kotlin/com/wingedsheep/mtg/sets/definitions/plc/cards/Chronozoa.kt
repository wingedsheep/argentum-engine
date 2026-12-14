package com.wingedsheep.mtg.sets.definitions.plc.cards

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
 * Chronozoa
 * {3}{U}
 * Creature — Illusion
 * 3/3
 * Flying
 * Vanishing 3
 * When this creature dies, if it had no time counters on it, create two tokens that are copies of it.
 *
 * The time counters are the ones it had as it died, whatever killed it: dying in response to
 * vanishing's sacrifice counts. The tokens copy it as it last existed, so one that was itself a
 * token, or another creature that had become a copy of Chronozoa, still makes two Chronozoas.
 */
val Chronozoa = card("Chronozoa") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Vanishing 3 (This creature enters with three time counters on it. At the beginning of your upkeep, remove a time counter from it. When the last is removed, sacrifice it.)\n" +
        "When this creature dies, if it had no time counters on it, create two tokens that are copies of it."

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.vanishing(3))

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.lastKnownSourceCounters(CounterType.TIME), ComparisonOperator.EQ, 0
        )
        effect = Effects.CreateTokenCopyOfSelf(count = 2)
        description = "When this creature dies, if it had no time counters on it, create two tokens that are copies of it."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "James Wong"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a77c1ac0-5548-42b0-aa46-d532b3518632.jpg?1783943162"
        ruling("2007-02-01", "The ability checks to see if Chronozoa had no time counters on it at the time it was put into a graveyard from the battlefield. This doesn't necessarily mean it must have been sacrificed due to vanishing; it could have been put into the graveyard some other way (say, while the sacrifice ability of vanishing is on the stack).")
        ruling("2007-02-01", "Chronozoa's last ability creates two Chronozoa tokens that each enter with three time counters and have all of Chronozoa's abilities.")
        ruling("2007-02-01", "If Chronozoa becomes a copy of another creature and is put into the graveyard from the battlefield, no copies will be created. If another creature becomes a copy of Chronozoa and is put into a graveyard from the battlefield (with no time counters on it), two copies of Chronozoa will be created.")
    }
}
