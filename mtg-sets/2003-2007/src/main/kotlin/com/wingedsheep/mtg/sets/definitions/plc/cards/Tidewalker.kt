package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Tidewalker
 * {2}{U}
 * Creature — Elemental
 * * / *
 * This creature enters with a time counter on it for each Island you control.
 * Vanishing
 * Tidewalker's power and toughness are each equal to the number of time counters on it.
 *
 * Numberless vanishing: the keyword is declared plain ([Keyword.VANISHING], no `Vanishing N`), so
 * the engine grants only its upkeep countdown and last-counter sacrifice and synthesizes no entry
 * counters — those come from the printed [EntersWithDynamicCounters] line instead. With no
 * Islands it enters with no counters, neither vanishing trigger can fire, and it dies as a 0/0.
 */
val Tidewalker = card("Tidewalker") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    oracleText = "This creature enters with a time counter on it for each Island you control.\n" +
        "Vanishing (At the beginning of your upkeep, remove a time counter from this creature. When the last is removed, sacrifice it.)\n" +
        "Tidewalker's power and toughness are each equal to the number of time counters on it."

    // "This creature enters with a time counter on it for each Island you control."
    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.TIME,
            count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Island")).count()
        )
    )

    keywords(Keyword.VANISHING)

    // "Tidewalker's power and toughness are each equal to the number of time counters on it."
    dynamicStats(DynamicAmounts.countersOnSelf(CounterType.TIME))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/9464c2aa-8f12-4654-89c5-3323d7e7ab73.jpg?1783943160"
        ruling(
            "2007-02-01",
            "Unless something is boosting Tidewalker's toughness, when the last time counter is removed, " +
                "it will be put into the graveyard as a state-based action for having 0 toughness before it " +
                "can be sacrificed as the result of vanishing."
        )
        ruling(
            "2007-02-01",
            "If you don't control any Islands when Tidewalker enters, its vanishing ability has no effect. " +
                "(It enters with no time counters on it, so neither of the vanishing triggers can trigger. " +
                "See \"Vanishing\" in the General Notes section above.) On the other hand, it will be 0/0 and " +
                "will be put into its owner's graveyard unless something is boosting its toughness."
        )
    }
}
