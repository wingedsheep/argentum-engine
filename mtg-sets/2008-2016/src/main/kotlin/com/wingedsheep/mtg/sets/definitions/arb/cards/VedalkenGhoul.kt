package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Vedalken Ghoul
 * {U}{B}
 * Creature — Vedalken Zombie
 * 1/1
 * Whenever this creature becomes blocked, defending player loses 4 life.
 */
val VedalkenGhoul = card("Vedalken Ghoul") {
    manaCost = "{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature \u2014 Vedalken Zombie"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature becomes blocked, defending player loses 4 life."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.LoseLife(4, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "32"
        artist = "Dave Kendall"
        flavorText = "For four nights following Ennor's death and the reclaiming of his etherium, its recipients were found slain, the etherium ripped from their bodies."
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01072149-fe5e-4139-b3b2-3810fd220c8e.jpg"
    }
}
