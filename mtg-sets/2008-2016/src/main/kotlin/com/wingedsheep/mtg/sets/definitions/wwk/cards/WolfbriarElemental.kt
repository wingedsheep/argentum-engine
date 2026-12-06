package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Wolfbriar Elemental
 * {2}{G}{G}
 * Creature — Elemental
 * 4/4
 *
 * Multikicker {G}
 * When this creature enters, create a 2/2 green Wolf creature token for each time it was kicked.
 *
 * Same shape as [LightkeeperOfEmeria]: multikicker records its payment count under
 * [ChoiceSlot.KICKED] and the self-entry trigger reads it through `castChoice(KICKED)` as the
 * token count (0 when unkicked or not cast).
 */
val WolfbriarElemental = card("Wolfbriar Elemental") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 4
    oracleText = "Multikicker {G} (You may pay an additional {G} any number of times as you cast this spell.)\n" +
        "When this creature enters, create a 2/2 green Wolf creature token for each time it was kicked."

    keywordAbility(KeywordAbility.multikicker("{G}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            count = DynamicAmounts.castChoice(ChoiceSlot.KICKED),
            power = 2,
            toughness = 2,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Wolf"),
        )
        description = "When this creature enters, create a 2/2 green Wolf creature token for each time it was kicked."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "118"
        artist = "Chippy"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35ffbd5e-113a-4f24-baa1-b65a5082d893.jpg?1783942041"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
