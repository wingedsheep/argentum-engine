package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked

/**
 * Citanul Woodreaders — Planar Chaos #125
 * {2}{G} · Creature — Human Druid · 1/4
 *
 * Kicker {2}{G} (You may pay an additional {2}{G} as you cast this spell.)
 * When this creature enters, if it was kicked, draw two cards.
 */
val CitanulWoodreaders = card("Citanul Woodreaders") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 4
    oracleText = "Kicker {2}{G} (You may pay an additional {2}{G} as you cast this spell.)\n" +
        "When this creature enters, if it was kicked, draw two cards."

    keywordAbility(KeywordAbility.kicker("{2}{G}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = WasKicked
        effect = Effects.DrawCards(2)
        description = "When this creature enters, if it was kicked, draw two cards."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Steven Belledin"
        flavorText = "They seek out living trees to glean age-old secrets from sap and wood."
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc14556a-1bf4-4024-ba5b-2a4753fc236b.jpg?1783943142"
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
    }
}
