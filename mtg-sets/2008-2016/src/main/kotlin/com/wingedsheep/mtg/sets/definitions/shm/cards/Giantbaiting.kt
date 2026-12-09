package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Giantbaiting
 * {2}{R/G}
 * Sorcery
 *
 * Create a 4/4 red and green Giant Warrior creature token with haste. Exile it at the beginning of
 * the next end step.
 * Conspire (As you cast this spell, you may tap two untapped creatures you control that share a
 * color with it. When you do, copy it.)
 *
 * - [Effects.CreateToken] with `exileAtStep = Step.END` arms the "exile it at the beginning of the
 *   next end step" delayed trigger for the created token.
 * - Conspire is declared as [KeywordAbility.Conspire] only; `CardBuilder` derives
 *   `Keyword.CONSPIRE`. The spell is red and green, so a creature of either colour can be tapped
 *   for it; the copy makes a second Giant that is exiled at the same end step.
 */
val Giantbaiting = card("Giantbaiting") {
    manaCost = "{2}{R/G}"
    typeLine = "Sorcery"
    oracleText = "Create a 4/4 red and green Giant Warrior creature token with haste. Exile it at the beginning of the next end step.\n" +
        "Conspire (As you cast this spell, you may tap two untapped creatures you control that share a color with it. When you do, copy it.)"

    keywordAbility(KeywordAbility.Conspire)

    spell {
        effect = Effects.CreateToken(
            power = 4,
            toughness = 4,
            colors = setOf(Color.RED, Color.GREEN),
            creatureTypes = setOf("Giant", "Warrior"),
            keywords = setOf(Keyword.HASTE),
            exileAtStep = Step.END
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "207"
        artist = "Trevor Hairsine"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fa3dd33-7240-4b32-b5ee-a67f24b42e4d.jpg"
    }
}
