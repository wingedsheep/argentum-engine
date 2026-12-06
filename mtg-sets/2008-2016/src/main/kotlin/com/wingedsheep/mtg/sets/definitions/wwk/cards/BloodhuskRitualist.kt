package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Bloodhusk Ritualist
 * {2}{B}
 * Creature — Vampire Shaman
 * 2/2
 *
 * Multikicker {B}
 * When this creature enters, target opponent discards a card for each time it was kicked.
 *
 * Same shape as [LightkeeperOfEmeria]: multikicker records its payment count under
 * [ChoiceSlot.KICKED] and the self-entry trigger reads it through `castChoice(KICKED)`
 * (0 when unkicked or not cast, so the opponent discards nothing).
 */
val BloodhuskRitualist = card("Bloodhusk Ritualist") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Shaman"
    power = 2
    toughness = 2
    oracleText = "Multikicker {B} (You may pay an additional {B} any number of times as you cast this spell.)\n" +
        "When this creature enters, target opponent discards a card for each time it was kicked."

    keywordAbility(KeywordAbility.multikicker("{B}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val opponent = target(Targets.Opponent)
        effect = Effects.Discard(DynamicAmounts.castChoice(ChoiceSlot.KICKED), opponent)
        description = "When this creature enters, target opponent discards a card for each time it was kicked."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b5445e2-1fa8-4c66-b441-892a76675810.jpg?1783942058"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
