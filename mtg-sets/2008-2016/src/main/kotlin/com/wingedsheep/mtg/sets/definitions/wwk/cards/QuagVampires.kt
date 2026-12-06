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
 * Quag Vampires
 * {B}
 * Creature — Vampire Rogue
 * 1/1
 *
 * Multikicker {1}{B}
 * Swampwalk
 * This creature enters with a +1/+1 counter on it for each time it was kicked.
 *
 * Same shape as [EnclaveElite]: multikicker records its payment count under
 * [ChoiceSlot.KICKED] and the entering replacement reads it (0 when unkicked or not cast).
 */
val QuagVampires = card("Quag Vampires") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Rogue"
    power = 1
    toughness = 1
    oracleText = "Multikicker {1}{B} (You may pay an additional {1}{B} any number of times as you cast this spell.)\n" +
        "Swampwalk (This creature can't be blocked as long as defending player controls a Swamp.)\n" +
        "This creature enters with a +1/+1 counter on it for each time it was kicked."

    keywordAbility(KeywordAbility.multikicker("{1}{B}"))
    keywords(Keyword.SWAMPWALK)

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = DynamicAmounts.castChoice(ChoiceSlot.KICKED)
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6f0220f-6120-433a-b37f-f655f25322c5.jpg?1783942055"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
