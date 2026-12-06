package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Enclave Elite
 * {2}{U}
 * Creature — Merfolk Soldier
 * 2/2
 *
 * Multikicker {1}{U}
 * Islandwalk
 * This creature enters with a +1/+1 counter on it for each time it was kicked.
 *
 * Same shape as [ApexHawks]: multikicker records its payment count under
 * [ChoiceSlot.KICKED] and the entering replacement reads it (0 when unkicked or not cast).
 */
val EnclaveElite = card("Enclave Elite") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Soldier"
    power = 2
    toughness = 2
    oracleText = "Multikicker {1}{U} (You may pay an additional {1}{U} any number of times as you cast this spell.)\n" +
        "Islandwalk (This creature can't be blocked as long as defending player controls an Island.)\n" +
        "This creature enters with a +1/+1 counter on it for each time it was kicked."

    keywordAbility(KeywordAbility.multikicker("{1}{U}"))
    keywords(Keyword.ISLANDWALK)

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = DynamicAmounts.castChoice(ChoiceSlot.KICKED)
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5af0ef2e-4273-432a-8d03-3480165f1be7.jpg?1783942062"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
