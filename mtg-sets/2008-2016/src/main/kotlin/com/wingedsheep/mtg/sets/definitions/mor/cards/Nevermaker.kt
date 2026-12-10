package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Nevermaker — Morningtide #44
 * {3}{U} · Creature — Elemental · 2/3
 *
 * Flying
 * When this creature leaves the battlefield, put target nonland permanent on top of its owner's
 * library.
 * Evoke {3}{U}
 */
val Nevermaker = card("Nevermaker") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 3
    oracleText = "Flying\nWhen this creature leaves the battlefield, put target nonland permanent on " +
        "top of its owner's library.\nEvoke {3}{U} (You may cast this spell for its evoke cost. If " +
        "you do, it's sacrificed when it enters.)"

    keywords(Keyword.FLYING)

    evoke = "{3}{U}"

    triggeredAbility {
        trigger = Triggers.self.leaves()
        val t = target(TargetFilter.NonlandPermanent)
        effect = Effects.PutOnTopOfLibrary(t)
        description = "When this creature leaves the battlefield, put target nonland permanent on " +
            "top of its owner's library."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "44"
        artist = "Chuck Lukacs"
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e1fa77d1-cd61-4ef8-a71f-7c92b1f3b074.jpg?1783942797"
        ruling(
            "2008-04-01",
            "Evoke doesn't change the timing of when you can cast the creature that has it. If you " +
                "could cast that creature spell only when you could cast a sorcery, the same is true " +
                "for cast it with evoke."
        )
        ruling(
            "2008-04-01",
            "If a creature spell cast with evoke changes controllers before it enters, it will still " +
                "be sacrificed when it enters. Similarly, if a creature cast with evoke changes " +
                "controllers after it enters but before its sacrifice ability resolves, it will still " +
                "be sacrificed. In both cases, the controller of the creature at the time it left the " +
                "battlefield will control its leaves-the-battlefield ability."
        )
        ruling(
            "2008-04-01",
            "When you cast a spell by paying its evoke cost, its mana cost doesn't change. You just " +
                "pay the evoke cost instead."
        )
        ruling(
            "2008-04-01",
            "Effects that cause you to pay more or less to cast a spell will cause you to pay that " +
                "much more or less while casting it for its evoke cost, too. That's because they " +
                "affect the total cost of the spell, not its mana cost."
        )
        ruling(
            "2008-04-01",
            "Whether evoke's sacrifice ability triggers when the creature enters depends on whether " +
                "the spell's controller chose to pay the evoke cost, not whether they actually paid " +
                "it (if it was reduced or otherwise altered by another ability, for example)."
        )
        ruling(
            "2008-04-01",
            "If you're casting a spell \"without paying its mana cost,\" you can't use its evoke " +
                "ability."
        )
    }
}
