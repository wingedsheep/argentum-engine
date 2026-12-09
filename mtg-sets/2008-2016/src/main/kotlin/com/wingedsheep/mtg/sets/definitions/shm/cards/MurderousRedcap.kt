package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Murderous Redcap
 * {2}{B/R}{B/R}
 * Creature — Goblin Assassin
 * 2 / 2
 *
 * When this creature enters, it deals damage equal to its power to any target.
 * Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the
 * battlefield under its owner's control with a -1/-1 counter on it.)
 *
 * - The damage reads the Redcap's power as the trigger resolves ([DynamicAmounts.sourcePower]),
 *   so a persisted Redcap (returned with a -1/-1 counter) deals 1, and a pumped one deals more.
 * - Persist is engine-live from [Keyword.PERSIST]; the returned Redcap is a new object, so its
 *   enters trigger fires again.
 */
val MurderousRedcap = card("Murderous Redcap") {
    manaCost = "{2}{B/R}{B/R}"
    typeLine = "Creature — Goblin Assassin"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, it deals damage equal to its power to any target.\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.PERSIST)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), t)
        description = "When this creature enters, it deals damage equal to its power to any target."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "192"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f7171f0-7d42-47c9-ab46-93c2bb42c914.jpg"
    }
}
