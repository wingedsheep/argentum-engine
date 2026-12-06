package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Deathforge Shaman — Worldwake #80 (canonical printing)
 * {4}{R} · Creature — Ogre Shaman · 4/3
 *
 * Multikicker {R}
 * When this creature enters, it deals damage to target player or planeswalker equal to twice the
 * number of times it was kicked.
 *
 * Same shape as [BloodhuskRitualist]: multikicker records its payment count under
 * [ChoiceSlot.KICKED] and the self-entry trigger reads it through `castChoice(KICKED)`, doubled
 * with `times 2` (0 when unkicked or not cast, so no damage is dealt).
 */
val DeathforgeShaman = card("Deathforge Shaman") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Shaman"
    power = 4
    toughness = 3
    oracleText = "Multikicker {R} (You may pay an additional {R} any number of times as you cast this spell.)\n" +
        "When this creature enters, it deals damage to target player or planeswalker equal to twice the " +
        "number of times it was kicked."

    keywordAbility(KeywordAbility.multikicker("{R}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(DynamicAmounts.castChoice(ChoiceSlot.KICKED) * 2, t)
        description = "When this creature enters, it deals damage to target player or planeswalker equal " +
            "to twice the number of times it was kicked."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "80"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cbd079fe-83fc-4a9d-8185-dfe620b9d1e0.jpg?1783942051"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
