package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Goblin Wardriver
 * {R}{R}
 * Creature — Goblin Warrior
 * 2/2
 *
 * Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end
 * of turn.)
 *
 * Battle cry is modeled from its reminder text, as on Accorder Paladin.
 */
val GoblinWardriver = card("Goblin Wardriver") {
    manaCost = "{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 2
    oracleText = "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 " +
        "until end of turn.)"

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

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "64"
        artist = "Chippy"
        flavorText = "\"A true warrior fights with whatever's handy.\"\n—Qerk of the Secret Warren"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e220c87-1223-4998-b0e5-23e2d930fa6b.jpg?1783941379"
    }
}
