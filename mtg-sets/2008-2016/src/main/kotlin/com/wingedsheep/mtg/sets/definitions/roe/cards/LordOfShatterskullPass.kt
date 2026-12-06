package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lord of Shatterskull Pass
 * {3}{R}
 * Creature — Minotaur Shaman
 * 3/3
 *
 * Level up {1}{R} ({1}{R}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-5 — 6/6
 * LEVEL 6+ — 6/6, "Whenever this creature attacks, it deals 6 damage to each creature defending
 * player controls."
 *
 * "Defending player" is the player this creature attacks (CR 508.5 and the multiplayer ruling), so
 * the referenced-player filter is used rather than `defendingPlayerControls()`, which would sweep
 * every defender in multiplayer.
 */
val LordOfShatterskullPass = card("Lord of Shatterskull Pass") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Shaman"
    oracleText = "Level up {1}{R} ({1}{R}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-5\n6/6\n" +
        "LEVEL 6+\n6/6\nWhenever this creature attacks, it deals 6 damage to each creature defending player controls."
    power = 3
    toughness = 3

    levelUp("{1}{R}")
    levelStriation(1, 5, power = 6, toughness = 6)
    levelStriation(6, power = 6, toughness = 6) {
        triggeredAbility {
            trigger = Triggers.self.attacks()
            effect = Patterns.Group.dealDamageToAll(
                6,
                GroupFilter(
                    GameObjectFilter.Creature.targetPlayerControls(EffectTarget.PlayerRef(Player.DefendingPlayer))
                ),
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "156"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b2159a7d-e37a-4c43-a7b9-1e7179a7e43b.jpg?1783941973"
        ruling("2010-06-15", "A creature's level is based on how many level counters it has on it, not how many times its level up ability has been activated or has resolved. If a leveler gets level counters due to some other effect (such as Clockspinning) or loses level counters for some reason (such as Vampire Hexmage), its level is changed accordingly.")
        ruling("2010-06-15", "The last ability triggers and resolves during the declare attackers step, before blockers are declared.")
        ruling("2010-06-15", "In a multiplayer game, the only player affected by the last ability is the one Lord of Shatterskull Pass is attacking (or the one who controls the planeswalker Lord of Shatterskull Pass is attacking).")
    }
}
