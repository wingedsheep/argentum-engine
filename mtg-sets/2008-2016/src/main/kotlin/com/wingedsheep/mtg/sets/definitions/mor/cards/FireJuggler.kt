package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Fire Juggler — Morningtide #90
 * {2}{R} · Creature — Goblin Shaman · 2/2
 *
 * Whenever this creature becomes blocked, clash with an opponent. If you win, this creature deals
 * 4 damage to each creature blocking it.
 *
 * Battle-Scarred Goblin's blocker sweep (`dealDamageToAll` over `Creature.blockingSource()`) behind
 * the printed clash gate.
 */
val FireJuggler = card("Fire Juggler") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature becomes blocked, clash with an opponent. If you win, this creature " +
        "deals 4 damage to each creature blocking it. (Each clashing player reveals the top card of their " +
        "library, then puts that card on their choice of the top or bottom. A player wins if their card had " +
        "a greater mana value.)"

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Patterns.Mechanic.clash(
            Patterns.Group.dealDamageToAll(4, GroupFilter(GameObjectFilter.Creature.blockingSource()))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Thomas Denmark"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f04d5eef-da88-496b-a902-b87b0b386f96.jpg?1783942787"
    }
}
