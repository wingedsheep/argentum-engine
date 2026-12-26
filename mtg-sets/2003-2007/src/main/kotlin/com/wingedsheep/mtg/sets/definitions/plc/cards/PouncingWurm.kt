package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EntersWithAbilities
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked

/**
 * Pouncing Wurm — Planar Chaos #136
 * {3}{G} · Creature — Wurm · 3/3
 *
 * Kicker {2}{G} (You may pay an additional {2}{G} as you cast this spell.)
 * If this creature was kicked, it enters with three +1/+1 counters on it and with haste.
 *
 * Both halves of the kicked clause are replacement effects, as on Pouncing Kavu: nothing uses the
 * stack, and the haste has no duration.
 */
val PouncingWurm = card("Pouncing Wurm") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 3
    toughness = 3
    oracleText = "Kicker {2}{G} (You may pay an additional {2}{G} as you cast this spell.)\n" +
        "If this creature was kicked, it enters with three +1/+1 counters on it and with haste."

    keywordAbility(KeywordAbility.kicker("{2}{G}"))

    replacementEffect(EntersWithCounters(
        counterType = CounterType.PLUS_ONE_PLUS_ONE,
        count = 3,
        selfOnly = true,
        condition = WasKicked
    ))
    replacementEffect(EntersWithAbilities(
        keywords = listOf(Keyword.HASTE),
        selfOnly = true,
        condition = WasKicked
    ))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "William O'Connor"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e48a2f3-9c30-4187-868e-33dbf5e279fc.jpg?1783943139"
        ruling(
            "2024-11-08",
            "If you put a permanent with a kicker ability onto the battlefield without casting it, you " +
                "can't kick it."
        )
        ruling(
            "2024-11-08",
            "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a " +
                "permanent spell, the token the copy of that spell becomes when it enters is also kicked."
        )
        ruling(
            "2024-11-08",
            "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if " +
                "the original was."
        )
        ruling(
            "2007-02-01",
            "If the Pouncing Wurm is kicked, Pouncing Wurm has haste permanently."
        )
    }
}
