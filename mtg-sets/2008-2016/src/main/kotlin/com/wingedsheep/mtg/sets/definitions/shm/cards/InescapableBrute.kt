package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustBeBlocked

/**
 * Inescapable Brute
 * {5}{R}
 * Creature — Giant Warrior
 * 3/3
 *
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 * This creature must be blocked if able.
 *
 * - "Must be blocked if able" is the *at least one* form of [MustBeBlocked] (`BlockerQuota.AT_LEAST_ONE`):
 *   the defending player must assign a blocker to it if able, and may keep the rest back.
 */
val InescapableBrute = card("Inescapable Brute") {
    manaCost = "{5}{R}"
    typeLine = "Creature — Giant Warrior"
    power = 3
    toughness = 3
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "This creature must be blocked if able."

    keywords(Keyword.WITHER)

    staticAbility {
        ability = MustBeBlocked()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "95"
        artist = "Nils Hamm"
        flavorText = "If you think you made it past him alive, he's just teasing you."
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab4a1d42-eaf8-424a-9649-5f3b4602bf0d.jpg?1783942748"
        ruling(
            "2008-05-01",
            "If Inescapable Brute is attacking, the defending player must assign at least one " +
                "blocker to it during the declare blockers step if that player controls any " +
                "creatures that could block Inescapable Brute."
        )
    }
}
