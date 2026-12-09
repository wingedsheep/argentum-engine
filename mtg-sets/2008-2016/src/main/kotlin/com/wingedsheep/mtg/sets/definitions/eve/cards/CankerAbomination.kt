package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Canker Abomination
 * {2}{B/G}{B/G}
 * Creature — Treefolk Horror
 * 6/6
 * As this creature enters, choose an opponent. This creature enters with a -1/-1 counter on it
 * for each creature that player controls.
 *
 * The opponent is recorded by [EntersWithChoice]`(ChoiceType.OPPONENT)` before the permanent
 * enters (CR 614.12a), and [EntersWithDynamicCounters] then counts the creatures
 * [Player.ChosenOpponent] controls on the pre-entry battlefield — the two are parts of the same
 * entry, so no player can act between the choice and the counters (the 2018-12-07 ruling).
 */
val CankerAbomination = card("Canker Abomination") {
    manaCost = "{2}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Treefolk Horror"
    power = 6
    toughness = 6
    oracleText = "As this creature enters, choose an opponent. This creature enters with a -1/-1 counter " +
        "on it for each creature that player controls."

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))
    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = DynamicAmounts.battlefield(Player.ChosenOpponent, GameObjectFilter.Creature).count(),
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "115"
        artist = "Brandon Kitkouski"
        flavorText = "Once the hideous disease takes hold, it spreads through both bark and mind."
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00fac2e0-b65e-4b84-9d7e-2a9b2ddfe970.jpg?1783942669"
        ruling(
            "2018-12-07",
            "You choose an opponent while Canker Abomination is entering the battlefield. No player may take " +
                "actions between the time you choose the opponent and the time Canker Abomination gets -1/-1 counters."
        )
    }
}
