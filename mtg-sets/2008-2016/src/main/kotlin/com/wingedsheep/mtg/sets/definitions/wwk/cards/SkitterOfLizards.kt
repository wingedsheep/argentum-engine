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
 * Skitter of Lizards
 * {R}
 * Creature — Lizard
 * 1/1
 *
 * Multikicker {1}{R}
 * Haste
 * This creature enters with a +1/+1 counter on it for each time it was kicked.
 *
 * Same shape as [EnclaveElite]: multikicker records its payment count under
 * [ChoiceSlot.KICKED] and the entering replacement reads it (0 when unkicked or not cast).
 */
val SkitterOfLizards = card("Skitter of Lizards") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 1
    toughness = 1
    oracleText = "Multikicker {1}{R} (You may pay an additional {1}{R} any number of times as you cast this spell.)\n" +
        "Haste\n" +
        "This creature enters with a +1/+1 counter on it for each time it was kicked."

    keywordAbility(KeywordAbility.multikicker("{1}{R}"))
    keywords(Keyword.HASTE)

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = DynamicAmounts.castChoice(ChoiceSlot.KICKED)
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "91"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/153c1465-9cbc-424b-8147-79e95fd45b3d.jpg?1783942047"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
