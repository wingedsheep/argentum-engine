package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Meadowboon — Morningtide #17
 * {2}{W}{W} · Creature — Elemental · 3/3
 *
 * When this creature leaves the battlefield, put a +1/+1 counter on each creature target player controls.
 * Evoke {3}{W}
 *
 * The trigger targets a player; the creatures that player controls are read as it resolves, so
 * Meadowboon itself (already gone) never receives a counter.
 */
val Meadowboon = card("Meadowboon") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 3
    oracleText = "When this creature leaves the battlefield, put a +1/+1 counter on each creature " +
        "target player controls.\nEvoke {3}{W} (You may cast this spell for its evoke cost. If you do, " +
        "it's sacrificed when it enters.)"

    evoke = "{3}{W}"

    triggeredAbility {
        trigger = Triggers.self.leaves()
        val player = target(Targets.Player)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.targetPlayerControls(player)),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        )
        description = "When this creature leaves the battlefield, put a +1/+1 counter on each " +
            "creature target player controls."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "17"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7f7a4e9-08c3-4600-9eb5-03ed01ea0738.jpg?1783942803"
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
