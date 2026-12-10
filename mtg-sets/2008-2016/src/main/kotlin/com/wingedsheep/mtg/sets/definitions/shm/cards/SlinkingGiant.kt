package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Slinking Giant
 * {2}{R}{R}
 * Creature — Giant Rogue
 * 4/4
 *
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 * Whenever this creature blocks or becomes blocked, it gets -3/-0 until end of turn.
 *
 * - The partner-less "blocks or becomes blocked" wording is one trigger per combat, which
 *   [Triggers.self.blocksOrBecomesBlocked] models by defaulting `oncePerCombat` on.
 */
val SlinkingGiant = card("Slinking Giant") {
    manaCost = "{2}{R}{R}"
    typeLine = "Creature — Giant Rogue"
    power = 4
    toughness = 4
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "Whenever this creature blocks or becomes blocked, it gets -3/-0 until end of turn."

    keywords(Keyword.WITHER)

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked()
        effect = Effects.ModifyStats(-3, 0, EffectTarget.Self)
        description = "Whenever this creature blocks or becomes blocked, it gets -3/-0 until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "106"
        artist = "Dave Kendall"
        flavorText = "\"I need a better hiding place.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b259c6cd-43c8-415e-baca-b31e2374631f.jpg?1783942745"
    }
}
