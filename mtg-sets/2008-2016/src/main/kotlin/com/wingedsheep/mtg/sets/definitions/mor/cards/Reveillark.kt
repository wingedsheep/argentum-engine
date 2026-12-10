package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Reveillark — Morningtide #22
 * {4}{W} · Creature — Elemental · 4/3
 *
 * Flying
 * When this creature leaves the battlefield, return up to two target creature cards with power 2 or
 * less from your graveyard to the battlefield.
 * Evoke {5}{W}
 *
 * "Up to two target" is one requirement (`count = 2, optional = true`), and the return runs once per
 * still-legal chosen target via [Effects.ForEachTarget] — zero, one or two cards all resolve.
 */
val Reveillark = card("Reveillark") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 3
    oracleText = "Flying\nWhen this creature leaves the battlefield, return up to two target creature " +
        "cards with power 2 or less from your graveyard to the battlefield.\nEvoke {5}{W} (You may " +
        "cast this spell for its evoke cost. If you do, it's sacrificed when it enters.)"

    keywords(Keyword.FLYING)

    evoke = "{5}{W}"

    triggeredAbility {
        trigger = Triggers.self.leaves()
        target = TargetObject(
            filter = TargetFilter.CreatureInYourGraveyard.powerAtMost(2),
            count = 2,
            optional = true,
        )
        effect = Effects.ForEachTarget(
            Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.ContextTarget(0)),
        )
        description = "When this creature leaves the battlefield, return up to two target creature " +
            "cards with power 2 or less from your graveyard to the battlefield."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/5629edd4-b5d3-43f8-8c7c-f9d916e35158.jpg?1783942803"
        ruling(
            "2018-12-07",
            "Reveillark's ability may target zero, one, or two creature cards in your graveyard. Each " +
                "target must have power 2 or less."
        )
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
