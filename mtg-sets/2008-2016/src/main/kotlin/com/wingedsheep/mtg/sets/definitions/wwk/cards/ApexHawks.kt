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
 * Apex Hawks
 * {2}{W}
 * Creature — Bird
 * 2/2
 *
 * Multikicker {1}{W}
 * Flying
 * This creature enters with a +1/+1 counter on it for each time it was kicked.
 *
 * Same shape as [EverflowingChalice]: multikicker records its payment count under
 * [ChoiceSlot.KICKED] and the entering replacement reads it (0 when unkicked or not cast).
 */
val ApexHawks = card("Apex Hawks") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 2
    toughness = 2
    oracleText = "Multikicker {1}{W} (You may pay an additional {1}{W} any number of times as you cast this spell.)\n" +
        "Flying\n" +
        "This creature enters with a +1/+1 counter on it for each time it was kicked."

    keywordAbility(KeywordAbility.multikicker("{1}{W}"))
    keywords(Keyword.FLYING)

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = DynamicAmounts.castChoice(ChoiceSlot.KICKED)
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "David Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9f038f0-6f50-4f89-855c-6bbd68d84436.jpg?1783942069"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
