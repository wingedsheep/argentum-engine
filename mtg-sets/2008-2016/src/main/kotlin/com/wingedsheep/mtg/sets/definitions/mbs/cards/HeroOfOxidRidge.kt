package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hero of Oxid Ridge
 * {2}{R}{R}
 * Creature — Human Knight
 * 4/2
 *
 * Haste
 * Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end
 * of turn.)
 * Whenever this creature attacks, creatures with power 1 or less can't block this turn.
 *
 * Battle cry is modeled from its reminder text, as on Accorder Paladin.
 *
 * The can't-block is a floating group restriction (`CantBlockGroup`), not a snapshot: it changes no
 * characteristics, so the affected set is not locked in on resolution (CR 611.2c) — power is checked
 * when blockers are declared, and creatures that enter later in the turn are covered too, exactly as
 * the rulings below describe. It affects every creature, including the controller's own.
 */
val HeroOfOxidRidge = card("Hero of Oxid Ridge") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Knight"
    power = 4
    toughness = 2
    oracleText = "Haste\n" +
        "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end " +
        "of turn.)\n" +
        "Whenever this creature attacks, creatures with power 1 or less can't block this turn."

    keywords(Keyword.HASTE)

    // Battle cry
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(
            GroupFilter(
                baseFilter = GameObjectFilter.Creature.attacking(),
                excludeSelf = true,
            ),
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity),
        )
        description = "Battle cry (Whenever this creature attacks, each other attacking creature gets " +
            "+1/+0 until end of turn.)"
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CantBlockGroup(GroupFilter.AllCreatures.powerAtMost(1))
        description = "Whenever this creature attacks, creatures with power 1 or less can't block this turn."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "66"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a516bce-3d2d-4e0f-afc7-27be3d88848c.jpg?1783941379"
        ruling(
            "2011-06-01",
            "The power of each creature is checked only when blocking creatures are declared. If a " +
                "creature has power 1 or less at that time, it can't block, even if its power was greater " +
                "than 1 when the last ability resolved."
        )
        ruling(
            "2011-06-01",
            "Creatures with power 1 or less can't block even if they weren't on the battlefield when the " +
                "last ability resolved."
        )
    }
}
