package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Gnarlid Pack
 * {1}{G}
 * Creature — Beast
 * 2/2
 *
 * Multikicker {1}{G}
 * This creature enters with a +1/+1 counter on it for each time it was kicked.
 *
 * Same shape as [EnclaveElite]: multikicker records its payment count under
 * [ChoiceSlot.KICKED] and the entering replacement reads it (0 when unkicked or not cast).
 */
val GnarlidPack = card("Gnarlid Pack") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 2
    oracleText = "Multikicker {1}{G} (You may pay an additional {1}{G} any number of times as you cast this spell.)\n" +
        "This creature enters with a +1/+1 counter on it for each time it was kicked."

    keywordAbility(KeywordAbility.multikicker("{1}{G}"))

    replacementEffect(
        EntersWithDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            count = DynamicAmounts.castChoice(ChoiceSlot.KICKED)
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Johann Bodin"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/68716387-c5ec-4967-be5f-723783722c64.jpg?1783942046"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
