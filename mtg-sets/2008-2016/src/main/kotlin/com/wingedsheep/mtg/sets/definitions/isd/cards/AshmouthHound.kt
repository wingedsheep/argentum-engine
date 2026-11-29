package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ashmouth Hound
 * {1}{R}
 * Creature — Elemental Dog
 * 2/1
 * Whenever this creature blocks or becomes blocked by a creature, this creature deals 1 damage to
 * that creature.
 *
 * Canonical ISD printing. Same shape as Ornery Goblin: one trigger per blocking/blocked creature,
 * damage aimed at the triggering entity.
 */
val AshmouthHound = card("Ashmouth Hound") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Dog"
    oracleText = "Whenever this creature blocks or becomes blocked by a creature, this creature deals 1 damage " +
        "to that creature."
    power = 2
    toughness = 1

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature)
        effect = Effects.DealDamage(1, EffectTarget.TriggeringEntity)
        description = "Whenever this creature blocks or becomes blocked by a creature, this creature deals 1 " +
            "damage to that creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Daarken"
        flavorText = "Its fiery paws make it easy to track, which is very useful when you want to go in " +
            "exactly the opposite direction."
        imageUri =
            "https://cards.scryfall.io/normal/front/9/0/900ff07e-e5d2-4fe6-ad1a-d0d7e1a272ea.jpg?1783940944"
        ruling(
            "2011-09-22",
            "Ashmouth Hound's ability triggers once for each creature it blocks or becomes blocked by.",
        )
    }
}
