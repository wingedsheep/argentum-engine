package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Lightkeeper of Emeria
 * {3}{W}
 * Creature — Angel
 * 2/4
 *
 * Multikicker {W}
 * Flying
 * When this creature enters, you gain 2 life for each time it was kicked.
 *
 * Same shape as [MarshalsAnthem]: multikicker records its payment count under [ChoiceSlot.KICKED]
 * and the self-entry trigger reads it through `castChoice(KICKED)` (0 when unkicked or not cast).
 */
val LightkeeperOfEmeria = card("Lightkeeper of Emeria") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 2
    toughness = 4
    oracleText = "Multikicker {W} (You may pay an additional {W} any number of times as you cast this spell.)\n" +
        "Flying\n" +
        "When this creature enters, you gain 2 life for each time it was kicked."

    keywordAbility(KeywordAbility.multikicker("{W}"))
    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(DynamicAmounts.castChoice(ChoiceSlot.KICKED) * 2)
        description = "When this creature enters, you gain 2 life for each time it was kicked."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "12"
        artist = "James Ryman"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79d0234f-d712-4ac3-bd3b-10f9c530e167.jpg?1783942067"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
