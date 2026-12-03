package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kuldotha Ringleader
 * {4}{R}
 * Creature — Giant Berserker
 * 4/4
 *
 * Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end
 * of turn.)
 * This creature attacks each combat if able.
 *
 * Battle cry is modeled from its reminder text, as on Goblin Wardriver.
 */
val KuldothaRingleader = card("Kuldotha Ringleader") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant Berserker"
    power = 4
    toughness = 4
    oracleText = "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 " +
        "until end of turn.)\nThis creature attacks each combat if able."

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

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "Greg Staples"
        flavorText = "Being surrounded by goblins is less objectionable when they're fighting *for* you."
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3cda5434-c0a5-4551-8e30-b1923f0001b8.jpg?1783941378"
    }
}
